package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.Result;
import com.warehouse.entity.Location;
import com.warehouse.entity.Warehouse;
import com.warehouse.service.WarehouseService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @GetMapping
    public Result<Page<Warehouse>> listWarehouses(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        return Result.success(warehouseService.listWarehouses(page, size, keyword));
    }

    @GetMapping("/all")
    public Result<List<Warehouse>> listAll() {
        return Result.success(warehouseService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Warehouse> getById(@PathVariable Long id) {
        return Result.success(warehouseService.getById(id));
    }

    @PostMapping
    public Result<Warehouse> create(@RequestBody Warehouse warehouse) {
        return Result.success(warehouseService.create(warehouse));
    }

    @PutMapping("/{id}")
    public Result<Warehouse> update(@PathVariable Long id, @RequestBody Warehouse warehouse) {
        warehouse.setId(id);
        return Result.success(warehouseService.update(warehouse));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        warehouseService.delete(id);
        return Result.success();
    }

    @GetMapping("/locations")
    public Result<Page<Location>> listLocations(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long warehouseId,
            @RequestParam(required = false) String zone,
            @RequestParam(required = false) Integer status) {
        return Result.success(warehouseService.listLocations(page, size, warehouseId, zone, status));
    }

    @PostMapping("/locations")
    public Result<Location> createLocation(@RequestBody Location location) {
        return Result.success(warehouseService.createLocation(location));
    }

    @PutMapping("/locations/{id}")
    public Result<Location> updateLocation(@PathVariable Long id, @RequestBody Location location) {
        location.setId(id);
        return Result.success(warehouseService.updateLocation(location));
    }

    @DeleteMapping("/locations/{id}")
    public Result<Void> deleteLocation(@PathVariable Long id) {
        warehouseService.deleteLocation(id);
        return Result.success();
    }
}
