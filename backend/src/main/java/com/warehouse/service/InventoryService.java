package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.Product;
import com.warehouse.mapper.InventoryMapper;
import com.warehouse.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class InventoryService {

    private final InventoryMapper inventoryMapper;
    private final ProductMapper productMapper;

    public Page<Inventory> listInventory(int page, int size, Long warehouseId, Long productId, String batchNo) {
        LambdaQueryWrapper<Inventory> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(Inventory::getWarehouseId, warehouseId);
        }
        if (productId != null) {
            wrapper.eq(Inventory::getProductId, productId);
        }
        if (batchNo != null && !batchNo.isEmpty()) {
            wrapper.like(Inventory::getBatchNo, batchNo);
        }
        wrapper.gt(Inventory::getQuantity, 0);
        wrapper.orderByDesc(Inventory::getUpdateTime);
        return inventoryMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Integer getTotalQuantity(Long productId, Long warehouseId) {
        return inventoryMapper.getTotalQuantity(productId, warehouseId);
    }

    public BigDecimal getTotalInventoryValue() {
        BigDecimal value = inventoryMapper.getTotalInventoryValue();
        return value != null ? value : BigDecimal.ZERO;
    }

    public Integer getActiveProductCount() {
        Integer count = inventoryMapper.getActiveProductCount();
        return count != null ? count : 0;
    }

    public List<Map<String, Object>> getTopInventoryByValue(Long warehouseId) {
        return inventoryMapper.getTopInventoryByValue(warehouseId);
    }

    public List<Product> getLowStockProducts() {
        List<Product> products = productMapper.selectList(
                new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1).gt(Product::getSafetyStock, 0));
        products.removeIf(p -> {
            Integer qty = inventoryMapper.getTotalQuantity(p.getId(), null);
            return qty != null && qty >= p.getSafetyStock();
        });
        return products;
    }
}
