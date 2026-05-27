package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.BusinessException;
import com.warehouse.entity.Location;
import com.warehouse.entity.Warehouse;
import com.warehouse.mapper.LocationMapper;
import com.warehouse.mapper.WarehouseMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WarehouseService {

    private final WarehouseMapper warehouseMapper;
    private final LocationMapper locationMapper;

    public Page<Warehouse> listWarehouses(int page, int size, String keyword) {
        LambdaQueryWrapper<Warehouse> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Warehouse::getWarehouseName, keyword)
                    .or().like(Warehouse::getWarehouseCode, keyword);
        }
        wrapper.orderByDesc(Warehouse::getCreateTime);
        return warehouseMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public List<Warehouse> listAll() {
        return warehouseMapper.selectList(
                new LambdaQueryWrapper<Warehouse>().eq(Warehouse::getStatus, 1));
    }

    public Warehouse getById(Long id) {
        return warehouseMapper.selectById(id);
    }

    public Warehouse create(Warehouse warehouse) {
        warehouse.setStatus(1);
        warehouse.setUsedArea(0.0);
        warehouseMapper.insert(warehouse);
        return warehouse;
    }

    public Warehouse update(Warehouse warehouse) {
        warehouseMapper.updateById(warehouse);
        return warehouse;
    }

    public void delete(Long id) {
        warehouseMapper.deleteById(id);
    }

    // 库位管理
    public Page<Location> listLocations(int page, int size, Long warehouseId, String zone, Integer status) {
        LambdaQueryWrapper<Location> wrapper = new LambdaQueryWrapper<>();
        if (warehouseId != null) {
            wrapper.eq(Location::getWarehouseId, warehouseId);
        }
        if (zone != null && !zone.isEmpty()) {
            wrapper.eq(Location::getZoneName, zone);
        }
        if (status != null) {
            wrapper.eq(Location::getStatus, status);
        }
        wrapper.orderByAsc(Location::getLocationCode);
        return locationMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public Location createLocation(Location location) {
        location.setUsedCapacity(0.0);
        location.setStatus(1);
        locationMapper.insert(location);
        return location;
    }

    public Location updateLocation(Location location) {
        locationMapper.updateById(location);
        return location;
    }

    public void deleteLocation(Long id) {
        locationMapper.deleteById(id);
    }
}
