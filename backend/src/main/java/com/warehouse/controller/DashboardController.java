package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        return Result.success(dashboardService.getOverview());
    }

    @GetMapping("/trends")
    public Result<Map<String, Object>> getTrends(@RequestParam(defaultValue = "7") int days) {
        return Result.success(dashboardService.getTrends(days));
    }

    @GetMapping("/top-inventory")
    public Result<List<Map<String, Object>>> getTopInventory(
            @RequestParam(required = false) Long warehouseId) {
        return Result.success(dashboardService.getTopInventory(warehouseId));
    }
}
