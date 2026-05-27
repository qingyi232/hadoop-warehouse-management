package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.dto.InboundOrderDTO;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InboundService {

    private final InboundOrderMapper inboundOrderMapper;
    private final InboundOrderItemMapper inboundOrderItemMapper;
    private final InventoryMapper inventoryMapper;
    private final LocationMapper locationMapper;
    private final ProductMapper productMapper;
    private final HBaseInventoryService hBaseInventoryService;
    private final HBaseFlowService hBaseFlowService;
    private final KafkaProducerService kafkaProducerService;
    private final HdfsArchiveService hdfsArchiveService;

    @Transactional
    public InboundOrder createOrder(InboundOrderDTO dto, String operator) {
        InboundOrder order = new InboundOrder();
        order.setOrderNo(generateOrderNo("IN"));
        order.setPurchaseOrderNo(dto.getPurchaseOrderNo());
        order.setWarehouseId(dto.getWarehouseId());
        order.setSupplier(dto.getSupplier());
        order.setStatus(0);
        order.setOperator(operator);
        order.setRemark(dto.getRemark());
        inboundOrderMapper.insert(order);

        if (dto.getItems() != null) {
            for (InboundOrderDTO.InboundItemDTO itemDTO : dto.getItems()) {
                Product product = productMapper.selectById(itemDTO.getProductId());
                if (product == null) {
                    throw new BusinessException("商品不存在: " + itemDTO.getProductId());
                }
                InboundOrderItem item = new InboundOrderItem();
                item.setOrderId(order.getId());
                item.setProductId(itemDTO.getProductId());
                item.setBatchNo(itemDTO.getBatchNo());
                item.setExpectedQuantity(itemDTO.getExpectedQuantity());
                item.setActualQuantity(itemDTO.getActualQuantity());
                item.setUnitPrice(itemDTO.getUnitPrice() != null ? itemDTO.getUnitPrice() : product.getPrice());
                item.setLocationId(itemDTO.getLocationId());
                item.setProductionDate(itemDTO.getProductionDate());
                item.setExpirationDate(itemDTO.getExpirationDate());
                item.setStatus(0);
                inboundOrderItemMapper.insert(item);
            }
        }
        return order;
    }

    public void approveOrder(Long orderId) {
        InboundOrder order = inboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (order.getStatus() != 0) {
            throw new BusinessException("只有待审核的入库单可以审核");
        }
        order.setStatus(1);
        inboundOrderMapper.updateById(order);
    }

    @Transactional
    public void receiveGoods(Long orderId, List<InboundOrderDTO.InboundItemDTO> receivedItems) {
        InboundOrder order = inboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        if (order.getStatus() != 1 && order.getStatus() != 2) {
            throw new BusinessException("入库单状态不允许收货");
        }
        order.setStatus(2);
        inboundOrderMapper.updateById(order);

        List<InboundOrderItem> items = inboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<InboundOrderItem>().eq(InboundOrderItem::getOrderId, orderId));

        for (InboundOrderItem item : items) {
            InboundOrderDTO.InboundItemDTO received = receivedItems.stream()
                    .filter(r -> r.getProductId().equals(item.getProductId()))
                    .findFirst().orElse(null);
            if (received != null) {
                item.setActualQuantity(received.getActualQuantity());
                if (!item.getExpectedQuantity().equals(received.getActualQuantity())) {
                    item.setStatus(3); // 异常
                } else {
                    item.setStatus(1); // 已收货
                }
                inboundOrderItemMapper.updateById(item);
            }
        }
    }

    @Transactional
    public void putOnShelf(Long orderId) {
        InboundOrder order = inboundOrderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException("入库单不存在");
        }
        List<InboundOrderItem> items = inboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<InboundOrderItem>().eq(InboundOrderItem::getOrderId, orderId));

        for (InboundOrderItem item : items) {
            if (item.getActualQuantity() == null || item.getActualQuantity() <= 0) continue;

            Long locationId = item.getLocationId();
            if (locationId == null) {
                List<Location> locations = locationMapper.findAvailableLocations(order.getWarehouseId(), 1);
                if (locations.isEmpty()) {
                    throw new BusinessException("没有可用库位");
                }
                locationId = locations.get(0).getId();
                item.setLocationId(locationId);
            }

            Inventory inventory = new Inventory();
            inventory.setWarehouseId(order.getWarehouseId());
            inventory.setLocationId(locationId);
            inventory.setProductId(item.getProductId());
            inventory.setBatchNo(item.getBatchNo());
            inventory.setQuantity(item.getActualQuantity());
            inventory.setLockedQuantity(0);
            inventory.setUnitPrice(item.getUnitPrice());
            inventory.setProductionDate(item.getProductionDate());
            inventory.setExpirationDate(item.getExpirationDate());
            inventoryMapper.insert(inventory);

            Location location = locationMapper.selectById(locationId);
            if (location != null) {
                location.setUsedCapacity(location.getUsedCapacity() + item.getActualQuantity());
                if (location.getUsedCapacity() >= location.getCapacity()) {
                    location.setStatus(3);
                } else {
                    location.setStatus(2);
                }
                locationMapper.updateById(location);
            }

            item.setStatus(2);
            inboundOrderItemMapper.updateById(item);

            // 同步到HBase库存表
            hBaseInventoryService.syncInventory(inventory);
            // 发送Kafka入库事件
            kafkaProducerService.sendInboundEvent(order.getOrderNo(), order.getWarehouseId(),
                    item.getProductId(), item.getBatchNo(), item.getActualQuantity(), order.getOperator());
            // 发送库存变更事件
            kafkaProducerService.sendInventoryChangeEvent(order.getWarehouseId(),
                    item.getProductId(), item.getBatchNo(), 0, item.getActualQuantity());
        }

        order.setStatus(3);
        inboundOrderMapper.updateById(order);

        // 归档到HDFS
        List<InboundOrderItem> allItems = inboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<InboundOrderItem>().eq(InboundOrderItem::getOrderId, orderId));
        hdfsArchiveService.archiveInboundOrder(order, allItems);
    }

    public Page<InboundOrder> listOrders(int page, int size, Integer status, String orderNo) {
        LambdaQueryWrapper<InboundOrder> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(InboundOrder::getStatus, status);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(InboundOrder::getOrderNo, orderNo);
        }
        wrapper.orderByDesc(InboundOrder::getCreateTime);
        return inboundOrderMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public InboundOrder getOrderDetail(Long orderId) {
        return inboundOrderMapper.selectById(orderId);
    }

    public List<InboundOrderItem> getOrderItems(Long orderId) {
        return inboundOrderItemMapper.selectList(
                new LambdaQueryWrapper<InboundOrderItem>().eq(InboundOrderItem::getOrderId, orderId));
    }

    public List<Location> recommendLocations(Long warehouseId, int limit) {
        return locationMapper.findAvailableLocations(warehouseId, limit);
    }

    private String generateOrderNo(String prefix) {
        return prefix + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
