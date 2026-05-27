package com.warehouse.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.warehouse.common.Result;
import com.warehouse.dto.StockCheckDTO;
import com.warehouse.entity.StockCheck;
import com.warehouse.entity.StockCheckItem;
import com.warehouse.service.StockCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stock-check")
@RequiredArgsConstructor
public class StockCheckController {

    private final StockCheckService stockCheckService;

    @PostMapping
    public Result<StockCheck> createCheck(@Valid @RequestBody StockCheckDTO dto, Authentication auth) {
        return Result.success(stockCheckService.createCheck(dto, auth.getName()));
    }

    @PutMapping("/{id}/submit")
    public Result<Void> submitResult(@PathVariable Long id, @RequestBody List<StockCheckItem> results) {
        stockCheckService.submitCheckResult(id, results);
        return Result.success();
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Void> approveCheck(@PathVariable Long id) {
        stockCheckService.approveCheck(id);
        return Result.success();
    }

    @GetMapping
    public Result<Page<StockCheck>> listChecks(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Integer status) {
        return Result.success(stockCheckService.listChecks(page, size, status));
    }

    @GetMapping("/{id}")
    public Result<Map<String, Object>> getCheckDetail(@PathVariable Long id) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("check", stockCheckService.getCheckDetail(id));
        detail.put("items", stockCheckService.getCheckItems(id));
        return Result.success(detail);
    }
}
