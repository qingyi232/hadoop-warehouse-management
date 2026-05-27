package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public Result<Map<String, Object>> generateReport(
            @RequestParam String type,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        return Result.success(reportService.generateReport(type, startDate, endDate));
    }

    @PostMapping("/daily")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> triggerDailyReport() {
        reportService.generateDailyReport();
        return Result.success("日报生成成功");
    }

    @PostMapping("/weekly")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> triggerWeeklyReport() {
        reportService.generateWeeklyReport();
        return Result.success("周报生成成功");
    }

    @PostMapping("/monthly")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<String> triggerMonthlyReport() {
        reportService.generateMonthlyReport();
        return Result.success("月报生成成功");
    }
}
