package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.dto.StockCheckDTO;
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
public class StockCheckService {

    private final StockCheckMapper stockCheckMapper;
    private final StockCheckItemMapper stockCheckItemMapper;
    private final InventoryMapper inventoryMapper;
    private final LocationMapper locationMapper;
    private final HBaseInventoryService hBaseInventoryService;
    private final HBaseFlowService hBaseFlowService;
    private final KafkaProducerService kafkaProducerService;
    private final HdfsArchiveService hdfsArchiveService;

    @Transactional
    public StockCheck createCheck(StockCheckDTO dto, String operator) {
        StockCheck check = new StockCheck();
        check.setCheckNo(generateCheckNo());
        check.setWarehouseId(dto.getWarehouseId());
        check.setCheckType(dto.getCheckType());
        check.setTargetZone(dto.getTargetZone());
        check.setStatus(0);
        check.setOperator(operator);
        check.setRemark(dto.getRemark());
        check.setTotalItems(0);
        check.setDiffItems(0);
        stockCheckMapper.insert(check);

        LambdaQueryWrapper<Inventory> invWrapper = new LambdaQueryWrapper<>();
        invWrapper.eq(Inventory::getWarehouseId, dto.getWarehouseId())
                  .gt(Inventory::getQuantity, 0);

        if ("ZONE".equals(dto.getCheckType()) && dto.getTargetZone() != null) {
            List<Location> zoneLocations = locationMapper.selectList(
                    new LambdaQueryWrapper<Location>()
                            .eq(Location::getWarehouseId, dto.getWarehouseId())
                            .eq(Location::getZoneName, dto.getTargetZone()));
            if (!zoneLocations.isEmpty()) {
                List<Long> locationIds = zoneLocations.stream()
                        .map(Location::getId).collect(java.util.stream.Collectors.toList());
                invWrapper.in(Inventory::getLocationId, locationIds);
            }
        } else if ("PRODUCT".equals(dto.getCheckType()) && dto.getProductId() != null) {
            invWrapper.eq(Inventory::getProductId, dto.getProductId());
        }

        List<Inventory> inventories = inventoryMapper.selectList(invWrapper);
        int totalItems = 0;
        for (Inventory inv : inventories) {
            StockCheckItem item = new StockCheckItem();
            item.setCheckId(check.getId());
            item.setProductId(inv.getProductId());
            item.setLocationId(inv.getLocationId());
            item.setInventoryId(inv.getId());
            item.setBatchNo(inv.getBatchNo());
            item.setSystemQuantity(inv.getQuantity());
            item.setActualQuantity(null);
            item.setDiffQuantity(null);
            item.setStatus(0);
            stockCheckItemMapper.insert(item);
            totalItems++;
        }

        check.setTotalItems(totalItems);
        stockCheckMapper.updateById(check);
        return check;
    }

    @Transactional
    public void submitCheckResult(Long checkId, List<StockCheckItem> results) {
        StockCheck check = stockCheckMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (check.getStatus() != 0 && check.getStatus() != 1) {
            throw new BusinessException("盘点单状态不允许提交结果");
        }

        int diffCount = 0;
        for (StockCheckItem result : results) {
            StockCheckItem item = stockCheckItemMapper.selectById(result.getId());
            if (item == null || !item.getCheckId().equals(checkId)) continue;

            item.setActualQuantity(result.getActualQuantity());
            item.setDiffQuantity(result.getActualQuantity() - item.getSystemQuantity());
            item.setDiffReason(result.getDiffReason());
            if (item.getDiffQuantity() != 0) {
                item.setStatus(2); // 有差异
                diffCount++;
            } else {
                item.setStatus(1); // 已盘-无差异
            }
            stockCheckItemMapper.updateById(item);
        }

        check.setStatus(2);
        check.setDiffItems(diffCount);
        stockCheckMapper.updateById(check);
    }

    @Transactional
    public void approveCheck(Long checkId) {
        StockCheck check = stockCheckMapper.selectById(checkId);
        if (check == null) {
            throw new BusinessException("盘点单不存在");
        }
        if (check.getStatus() != 2) {
            throw new BusinessException("只有已完成的盘点单可以审核");
        }

        List<StockCheckItem> items = stockCheckItemMapper.selectList(
                new LambdaQueryWrapper<StockCheckItem>()
                        .eq(StockCheckItem::getCheckId, checkId)
                        .eq(StockCheckItem::getStatus, 2));

        for (StockCheckItem item : items) {
            if (item.getActualQuantity() != null && item.getInventoryId() != null) {
                Inventory inv = inventoryMapper.selectById(item.getInventoryId());
                if (inv != null) {
                    int oldQty = inv.getQuantity();
                    inv.setQuantity(item.getActualQuantity());
                    inventoryMapper.updateById(inv);
                    // 同步HBase库存
                    hBaseInventoryService.syncInventory(inv);
                    // 记录HBase盘点流水
                    hBaseFlowService.recordStockCheckFlow(check.getCheckNo(), check.getWarehouseId(),
                            item.getProductId(), oldQty, item.getActualQuantity(), check.getOperator());
                }
            }
            item.setStatus(3);
            stockCheckItemMapper.updateById(item);
        }

        check.setStatus(3);
        stockCheckMapper.updateById(check);

        // 发送Kafka盘点事件
        kafkaProducerService.sendStockCheckEvent(check.getCheckNo(), check.getWarehouseId(),
                check.getCheckType(), check.getOperator());
        // 归档到HDFS
        List<StockCheckItem> allItems = stockCheckItemMapper.selectList(
                new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getCheckId, checkId));
        hdfsArchiveService.archiveStockCheck(check, allItems);
    }

    public Page<StockCheck> listChecks(int page, int size, Integer status) {
        LambdaQueryWrapper<StockCheck> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(StockCheck::getStatus, status);
        }
        wrapper.orderByDesc(StockCheck::getCreateTime);
        return stockCheckMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public StockCheck getCheckDetail(Long checkId) {
        return stockCheckMapper.selectById(checkId);
    }

    public List<StockCheckItem> getCheckItems(Long checkId) {
        return stockCheckItemMapper.selectList(
                new LambdaQueryWrapper<StockCheckItem>().eq(StockCheckItem::getCheckId, checkId));
    }

    private String generateCheckNo() {
        return "CK" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + String.format("%04d", (int) (Math.random() * 10000));
    }
}
