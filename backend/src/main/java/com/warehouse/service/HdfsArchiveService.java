package com.warehouse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouse.entity.InboundOrder;
import com.warehouse.entity.OutboundOrder;
import com.warehouse.entity.StockCheck;
import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class HdfsArchiveService {

    private final FileSystem fileSystem;
    private final ObjectMapper objectMapper;

    public HdfsArchiveService(@org.springframework.lang.Nullable FileSystem fileSystem, ObjectMapper objectMapper) {
        this.fileSystem = fileSystem;
        this.objectMapper = objectMapper;
    }

    /**
     * 归档入库单到HDFS
     */
    public void archiveInboundOrder(InboundOrder order, List<?> items) {
        if (fileSystem == null) return;
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filePath = String.format("/warehouse/archive/inbound/%s/%s.json", date, order.getOrderNo());
        try {
            Map<String, Object> data = Map.of("order", order, "items", items, "archiveTime", LocalDateTime.now().toString());
            writeJsonToHdfs(filePath, data);
            log.info("入库单归档到HDFS成功: {}", filePath);
        } catch (Exception e) {
            log.error("入库单归档到HDFS失败: {}", order.getOrderNo(), e);
        }
    }

    /**
     * 归档出库单到HDFS
     */
    public void archiveOutboundOrder(OutboundOrder order, List<?> items) {
        if (fileSystem == null) return;
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filePath = String.format("/warehouse/archive/outbound/%s/%s.json", date, order.getOrderNo());
        try {
            Map<String, Object> data = Map.of("order", order, "items", items, "archiveTime", LocalDateTime.now().toString());
            writeJsonToHdfs(filePath, data);
            log.info("出库单归档到HDFS成功: {}", filePath);
        } catch (Exception e) {
            log.error("出库单归档到HDFS失败: {}", order.getOrderNo(), e);
        }
    }

    /**
     * 归档盘点单到HDFS
     */
    public void archiveStockCheck(StockCheck check, List<?> items) {
        if (fileSystem == null) return;
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filePath = String.format("/warehouse/archive/stockcheck/%s/%s.json", date, check.getCheckNo());
        try {
            Map<String, Object> data = Map.of("check", check, "items", items, "archiveTime", LocalDateTime.now().toString());
            writeJsonToHdfs(filePath, data);
            log.info("盘点单归档到HDFS成功: {}", filePath);
        } catch (Exception e) {
            log.error("盘点单归档到HDFS失败: {}", check.getCheckNo(), e);
        }
    }

    /**
     * 保存报表数据到HDFS
     */
    public void saveReport(String reportType, String reportName, Object reportData) {
        if (fileSystem == null) return;
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filePath = String.format("/warehouse/reports/%s/%s/%s.json", reportType, date, reportName);
        try {
            writeJsonToHdfs(filePath, reportData);
            log.info("报表归档到HDFS成功: {}", filePath);
        } catch (Exception e) {
            log.error("报表归档到HDFS失败: {}", filePath, e);
        }
    }

    /**
     * 保存操作日志到HDFS
     */
    public void archiveOperationLog(String logContent) {
        if (fileSystem == null) return;
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String filePath = String.format("/warehouse/logs/%s/operations_%d.log", date, System.currentTimeMillis());
        try {
            Path path = new Path(filePath);
            Path parent = path.getParent();
            if (!fileSystem.exists(parent)) {
                fileSystem.mkdirs(parent);
            }
            try (FSDataOutputStream out = fileSystem.create(path, true)) {
                out.write(logContent.getBytes(StandardCharsets.UTF_8));
            }
            log.debug("操作日志归档到HDFS成功: {}", filePath);
        } catch (IOException e) {
            log.error("操作日志归档到HDFS失败", e);
        }
    }

    private void writeJsonToHdfs(String filePath, Object data) throws IOException {
        Path path = new Path(filePath);
        Path parent = path.getParent();
        if (!fileSystem.exists(parent)) {
            fileSystem.mkdirs(parent);
        }
        try (FSDataOutputStream out = fileSystem.create(path, true)) {
            String json = objectMapper.writeValueAsString(data);
            out.write(json.getBytes(StandardCharsets.UTF_8));
        }
    }

    /**
     * 读取HDFS上的归档文件
     */
    public String readArchive(String filePath) {
        if (fileSystem == null) return null;
        try {
            Path path = new Path(filePath);
            if (!fileSystem.exists(path)) {
                return null;
            }
            try (var in = fileSystem.open(path)) {
                return new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            log.error("读取HDFS归档失败: {}", filePath, e);
            return null;
        }
    }
}
