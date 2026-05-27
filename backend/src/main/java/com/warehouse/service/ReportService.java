package com.warehouse.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.warehouse.entity.*;
import com.warehouse.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final InboundOrderMapper inboundOrderMapper;
    private final InboundOrderItemMapper inboundOrderItemMapper;
    private final OutboundOrderMapper outboundOrderMapper;
    private final OutboundOrderItemMapper outboundOrderItemMapper;
    private final InventoryMapper inventoryMapper;
    private final ProductMapper productMapper;
    private final WarehouseMapper warehouseMapper;
    private final HdfsArchiveService hdfsArchiveService;

    /**
     * 每日凌晨1点生成日报
     */
    @Scheduled(cron = "0 0 1 * * ?")
    public void generateDailyReport() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        Map<String, Object> report = buildReport(yesterday, yesterday, "daily");
        hdfsArchiveService.saveReport("daily", yesterday.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), report);
        log.info("日报生成完成: {}", yesterday);
    }

    /**
     * 每周一凌晨2点生成周报
     */
    @Scheduled(cron = "0 0 2 ? * MON")
    public void generateWeeklyReport() {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.minusDays(6);
        Map<String, Object> report = buildReport(startDate, endDate, "weekly");
        hdfsArchiveService.saveReport("weekly",
                startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "_" +
                endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), report);
        log.info("周报生成完成: {} ~ {}", startDate, endDate);
    }

    /**
     * 每月1号凌晨3点生成月报
     */
    @Scheduled(cron = "0 0 3 1 * ?")
    public void generateMonthlyReport() {
        LocalDate endDate = LocalDate.now().minusDays(1);
        LocalDate startDate = endDate.withDayOfMonth(1);
        Map<String, Object> report = buildReport(startDate, endDate, "monthly");
        hdfsArchiveService.saveReport("monthly",
                endDate.format(DateTimeFormatter.ofPattern("yyyy-MM")), report);
        log.info("月报生成完成: {}", endDate.format(DateTimeFormatter.ofPattern("yyyy-MM")));
    }

    /**
     * 手动触发报表生成
     */
    public Map<String, Object> generateReport(String type, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> report = buildReport(startDate, endDate, type);
        hdfsArchiveService.saveReport(type,
                startDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")) + "_" +
                endDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), report);
        return report;
    }

    private Map<String, Object> buildReport(LocalDate startDate, LocalDate endDate, String reportType) {
        LocalDateTime startTime = startDate.atStartOfDay();
        LocalDateTime endTime = endDate.atTime(LocalTime.MAX);

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reportType", reportType);
        report.put("startDate", startDate.toString());
        report.put("endDate", endDate.toString());
        report.put("generateTime", LocalDateTime.now().toString());

        // 出入库汇总
        LambdaQueryWrapper<InboundOrder> inboundWrapper = new LambdaQueryWrapper<>();
        inboundWrapper.between(InboundOrder::getCreateTime, startTime, endTime);
        long totalInbound = inboundOrderMapper.selectCount(inboundWrapper);
        long completedInbound = inboundOrderMapper.selectCount(
                inboundWrapper.clone().eq(InboundOrder::getStatus, 3));

        LambdaQueryWrapper<OutboundOrder> outboundWrapper = new LambdaQueryWrapper<>();
        outboundWrapper.between(OutboundOrder::getCreateTime, startTime, endTime);
        long totalOutbound = outboundOrderMapper.selectCount(outboundWrapper);
        long completedOutbound = outboundOrderMapper.selectCount(
                outboundWrapper.clone().eq(OutboundOrder::getStatus, 3));

        report.put("inboundSummary", Map.of(
                "total", totalInbound, "completed", completedInbound,
                "completionRate", totalInbound > 0 ? Math.round(completedInbound * 100.0 / totalInbound) + "%" : "0%"));
        report.put("outboundSummary", Map.of(
                "total", totalOutbound, "completed", completedOutbound,
                "completionRate", totalOutbound > 0 ? Math.round(completedOutbound * 100.0 / totalOutbound) + "%" : "0%"));

        // 库存概况
        BigDecimal totalValue = inventoryMapper.getTotalInventoryValue();
        Integer activeProducts = inventoryMapper.getActiveProductCount();
        report.put("inventorySummary", Map.of(
                "totalValue", totalValue != null ? totalValue : BigDecimal.ZERO,
                "activeProductCount", activeProducts != null ? activeProducts : 0));

        // 库存周转率 = 出库金额 / 平均库存价值
        report.put("turnoverRate", calculateTurnoverRate(startTime, endTime, totalValue));

        // 按仓库统计
        List<Warehouse> warehouses = warehouseMapper.selectList(null);
        List<Map<String, Object>> warehouseStats = new ArrayList<>();
        for (Warehouse w : warehouses) {
            List<Map<String, Object>> topItems = inventoryMapper.getTopInventoryByValue(w.getId());
            warehouseStats.add(Map.of(
                    "warehouseId", w.getId(),
                    "warehouseName", w.getWarehouseName(),
                    "topInventory", topItems));
        }
        report.put("warehouseStats", warehouseStats);

        return report;
    }

    private String calculateTurnoverRate(LocalDateTime start, LocalDateTime end, BigDecimal avgInventoryValue) {
        if (avgInventoryValue == null || avgInventoryValue.compareTo(BigDecimal.ZERO) == 0) {
            return "0.00";
        }
        // 简化计算：统计期间出库总价值
        LambdaQueryWrapper<OutboundOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OutboundOrder::getStatus, 3).between(OutboundOrder::getCreateTime, start, end);
        List<OutboundOrder> orders = outboundOrderMapper.selectList(wrapper);

        BigDecimal outboundValue = BigDecimal.ZERO;
        for (OutboundOrder order : orders) {
            LambdaQueryWrapper<OutboundOrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OutboundOrderItem::getOrderId, order.getId());
            List<OutboundOrderItem> items = outboundOrderItemMapper.selectList(itemWrapper);
            for (OutboundOrderItem item : items) {
                if (item.getUnitPrice() != null && item.getPickedQuantity() != null) {
                    outboundValue = outboundValue.add(
                            item.getUnitPrice().multiply(BigDecimal.valueOf(item.getPickedQuantity())));
                }
            }
        }

        return outboundValue.divide(avgInventoryValue, 4, RoundingMode.HALF_UP).toString();
    }
}
