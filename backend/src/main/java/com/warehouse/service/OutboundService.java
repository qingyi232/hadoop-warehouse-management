package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.dto.OutboundOrderDTO;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class OutboundService {

    private final OutboundOrderMapper outboundOrderMapper;
    private final OutboundOrderItemMapper outboundOrderItemMapper;
    private final InventoryMapper inventoryMapper;
    private final LocationMapper locationMapper;
    private final HBaseInventoryService hBaseInventoryService;
    private final HBaseFlowService hBaseFlowService;
    private final KafkaProducerService kafkaProducerService;
    private final HdfsArchiveService hdfsArchiveService;

    @Transactional
    public OutboundOrder createOrder(OutboundOrderDTO dto, String operator) {
        OutboundOrder order = new OutboundOrder();
        order.setOrderNo(generateOrderNo("OUT"));
        order.setSalesOrderNo(dto.getSalesOrderNo());
        order.setWarehouseId(dto.getWarehouseId());
        order.setCustomer(dto.getCustomer());
        order.setStatus(0);
        order.setOperator(operator);
        order.setRemark(dto.getRemark());
        outboundOrderMapper.insert(order);

        if (dto.getItems() != null) {
            for (OutboundOrderDTO.OutboundItemDTO itemDTO : dto.getItems()) {
                Integer totalQty = inventoryMapper.getTotalQuantity(itemDTO.getProductId(), dto.getWarehouseId());
                if (totalQty == null || totalQty < itemDTO.getRequiredQuantity()) {
                    throw new BusinessException("商品库存不足，商品ID: " + itemDTO.getProductId()
                            + "，可用: " + (totalQty == null ? 0 : totalQty) + "，需求: " + itemDTO.getRequiredQuantity());
                }

                OutboundOrderItem item = new OutboundOrderItem();
                item.setOrderId(order.getId());
                item.setProductId(itemDTO.getProductId());
                item.setBatchNo(itemDTO.getBatchNo());
                item.setRequiredQuantity(itemDTO.getRequiredQuantity());
                item.setPickedQuantity(0);
                item.setUnitPrice(itemDTO.getUnitPrice());
                item.setStatus(0);
                outboundOrderItemMapper.insert(item);
            }
        }
        return order;
    }

    public void approveOrder(Long orderId) {
        OutboundOrder order = outboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待审核的出库单可以审核");
        }
        order.setStatus(1);
        outboundOrderMapper.updateById(order);
    }

    @Transactional
    public void pickGoods(Long orderId, Long itemId, Integer pickedQuantity, String barcode) {
        OutboundOrder order = outboundOrderMapper.selectById(orderId);
        if (order == null || (order.getStatus() != 1 && order.getStatus() != 2)) {
            throw new BusinessException("出库单状态不允许拣货");
        }

        OutboundOrderItem item = outboundOrderItemMapper.selectById(itemId);
        if (item == null || !item.getOrderId().equals(orderId)) {
            throw new BusinessException("拣货明细不存在");
        }

        item.setPickedQuantity(pickedQuantity);
        if (pickedQuantity.equals(item.getRequiredQuantity())) {
            item.setStatus(1);
        } else {
            item.setStatus(3); // 异常
        }
        outboundOrderItemMapper.updateById(item);

        order.setStatus(2);
        outboundOrderMapper.updateById(order);
    }

    @Transactional
    public void confirmOutbound(Long orderId) {
        OutboundOrder order = outboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("出库单不存在");
        }
        if (order.getStatus() != 2) {
            throw new BusinessException("出库单状态不允许确认出库");
        }

        List<OutboundOrderItem> items = outboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<OutboundOrderItem>().eq(OutboundOrderItem::getOrderId, orderId));

        for (OutboundOrderItem item : items) {
            if (item.getPickedQuantity() == null || item.getPickedQuantity() <= 0) continue;
            int remaining = item.getPickedQuantity();
            List<Inventory> inventories = inventoryMapper.selectList(
                    new LambdaQueryWrapper<Inventory>()
                            .eq(Inventory::getProductId, item.getProductId())
                            .eq(Inventory::getWarehouseId, order.getWarehouseId())
                            .gt(Inventory::getQuantity, 0)
                            .orderByAsc(Inventory::getCreateTime));

            for (Inventory inv : inventories) {
                if (remaining <= 0) break;
                int deduct = Math.min(remaining, inv.getQuantity());
                int result = inventoryMapper.deductQuantity(inv.getId(), deduct);
                if (result > 0) {
                    remaining -= deduct;
                    Location location = locationMapper.selectById(inv.getLocationId());
                    if (location != null) {
                        location.setUsedCapacity(Math.max(0, location.getUsedCapacity() - deduct));
                        if (location.getUsedCapacity() <= 0) {
                            location.setStatus(1);
                        } else {
                            location.setStatus(2);
                        }
                        locationMapper.updateById(location);
                    }
                }
            }
            if (remaining > 0) {
                throw new BusinessException("商品库存扣减失败，库存不足");
            }
            item.setStatus(2);
            outboundOrderItemMapper.updateById(item);

            // HBase原子扣减库存
            List<Inventory> invList = inventoryMapper.selectList(
                    new LambdaQueryWrapper<Inventory>()
                            .eq(Inventory::getProductId, item.getProductId())
                            .eq(Inventory::getWarehouseId, order.getWarehouseId())
                            .gt(Inventory::getQuantity, 0));
            for (Inventory inv : invList) {
                hBaseInventoryService.syncInventory(inv);
            }
            // 发送Kafka出库事件
            kafkaProducerService.sendOutboundEvent(order.getOrderNo(), order.getWarehouseId(),
                    item.getProductId(), item.getBatchNo(), item.getPickedQuantity(), order.getOperator());
        }

        order.setStatus(3);
        outboundOrderMapper.updateById(order);

        // 归档到HDFS
        List<OutboundOrderItem> allItems = outboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<OutboundOrderItem>().eq(OutboundOrderItem::getOrderId, orderId));
        hdfsArchiveService.archiveOutboundOrder(order, allItems);
    }

    public Page<OutboundOrder> listOrders(int page, int size, Integer status, String orderNo) {
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(OutboundOrder::getStatus, status);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(OutboundOrder::getOrderNo, orderNo);
        }
        wrapper.orderByDesc(OutboundOrder::getCreateTime);
        return outboundOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public OutboundOrder getOrderDetail(Long orderId) {
        return outboundOrderMapper.selectById(orderId);
    }

    public List<OutboundOrderItem> getOrderItems(Long orderId) {
        return outboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<OutboundOrderItem>().eq(OutboundOrderItem::getOrderId, orderId));
    }

    private String generateOrderNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
