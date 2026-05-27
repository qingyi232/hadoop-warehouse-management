package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.Result;
import com.warehouse.entity.Inventory;
import com.warehouse.entity.Product;
import com.warehouse.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping
    public Result<Page<Inventory>> listInventory(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) String batchNo) {
        return Result.success(inventoryService.listInventory(page, size, warehouseId, productId, batchNo));
    }

    @GetMapping("/total")
    public Result<Integer> getTotalQuantity(@RequestParam Long productId,
                                            @RequestParam(required = false) Long warehouseId) {
        return Result.success(inventoryService.getTotalQuantity(productId, warehouseId));
    }

    @GetMapping("/low-stock")
    public Result<List<Product>> getLowStockProducts() {
        return Result.success(inventoryService.getLowStockProducts());
    }

    @GetMapping("/top")
    public Result<List<Map<String, Object>>> getTopInventory(
            @RequestParam(required = false) Long warehouseId) {
        return Result.success(inventoryService.getTopInventoryByValue(warehouseId));
    }
}
