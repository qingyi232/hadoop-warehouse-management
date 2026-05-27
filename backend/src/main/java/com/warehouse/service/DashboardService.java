package com.warehouse.service;

import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final InventoryMapper inventoryMapper;
    private final InboundOrderMapper inboundOrderMapper;
    private final OutboundOrderMapper outboundOrderMapper;
    private final WarehouseMapper warehouseMapper;
    private final ProductMapper productMapper;
    private final LocationMapper locationMapper;

    public Map<String, Object> getOverview() {
        Map<String, Object> data = new HashMap<>();
        BigDecimal totalValue = inventoryMapper.getTotalInventoryValue();
        data.put("totalInventoryValue", totalValue != null ? totalValue : BigDecimal.ZERO);
        data.put("activeProductCount", inventoryMapper.getActiveProductCount());
        data.put("todayInboundCount", inboundOrderMapper.getTodayInboundCount());
        data.put("todayOutboundCount", outboundOrderMapper.getTodayOutboundCount());
        Long totalLocations = locationMapper.selectCount(null);
        Long usedLocations = locationMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.warehouse.entity.Location>()
                        .in(com.warehouse.entity.Location::getStatus, 2, 3));
        data.put("totalLocations", totalLocations);
        data.put("usedLocations", usedLocations);
        data.put("locationUsageRate", totalLocations > 0 ?
                Math.round(usedLocations * 100.0 / totalLocations) : 0);
        return data;
    }

    public Map<String, Object> getTrends(int days) {
        Map<String, Object> data = new HashMap<>();
        data.put("inboundTrend", inboundOrderMapper.getInboundTrend(days));
        data.put("outboundTrend", outboundOrderMapper.getOutboundTrend(days));
        return data;
    }

    public List<Map<String, Object>> getTopInventory(Long warehouseId) {
        return inventoryMapper.getTopInventoryByValue(warehouseId);
    }
}
