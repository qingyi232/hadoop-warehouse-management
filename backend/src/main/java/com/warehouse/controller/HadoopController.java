package com.warehouse.controller;

import com.warehouse.common.Result;
import com.warehouse.config.KafkaConfig;
import com.warehouse.service.HBaseFlowService;
import com.warehouse.service.HBaseInventoryService;
import com.warehouse.service.HdfsArchiveService;
import lombok.RequiredArgsConstructor;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.hbase.client.Connection;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/hadoop")
public class HadoopController {

    private final HBaseInventoryService hBaseInventoryService;
    private final HBaseFlowService hBaseFlowService;
    private final HdfsArchiveService hdfsArchiveService;
    private final Connection hbaseConnection;
    private final FileSystem fileSystem;

    @Value("${spring.kafka.bootstrap-servers:localhost:9092}")
    private String kafkaBootstrapServers;

    public HadoopController(HBaseInventoryService hBaseInventoryService,
                            HBaseFlowService hBaseFlowService,
                            HdfsArchiveService hdfsArchiveService,
                            @org.springframework.lang.Nullable Connection hbaseConnection,
                            @org.springframework.lang.Nullable FileSystem fileSystem) {
        this.hBaseInventoryService = hBaseInventoryService;
        this.hBaseFlowService = hBaseFlowService;
        this.hdfsArchiveService = hdfsArchiveService;
        this.hbaseConnection = hbaseConnection;
        this.fileSystem = fileSystem;
    }

    @GetMapping("/status")
    public Result<Map<String, Object>> getHadoopStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        // HBase状态
        try {
            boolean hbaseOk = hbaseConnection != null && !hbaseConnection.isClosed();
            status.put("hbaseConnected", hbaseOk);
            if (hbaseOk) {
                status.put("hbaseClusterId", hbaseConnection.getAdmin().getClusterMetrics().getClusterId());
                status.put("hbaseRegionServers", hbaseConnection.getAdmin().getClusterMetrics().getLiveServerMetrics().size());
            }
        } catch (Exception e) {
            status.put("hbaseConnected", false);
            status.put("hbaseError", e.getMessage());
        }
        // HDFS状态
        try {
            boolean hdfsOk = fileSystem != null;
            status.put("hdfsConnected", hdfsOk);
            if (hdfsOk) {
                status.put("hdfsUri", fileSystem.getUri().toString());
                org.apache.hadoop.fs.FsStatus fsStatus = fileSystem.getStatus();
                long totalGB = fsStatus.getCapacity() / (1024 * 1024 * 1024);
                long usedGB = fsStatus.getUsed() / (1024 * 1024 * 1024);
                long remainGB = fsStatus.getRemaining() / (1024 * 1024 * 1024);
                status.put("hdfsTotalGB", totalGB);
                status.put("hdfsUsedGB", usedGB);
                status.put("hdfsRemainingGB", remainGB);
                status.put("hdfsUsageRate", totalGB > 0 ? Math.round(usedGB * 100.0 / totalGB) + "%" : "0%");
            }
        } catch (Exception e) {
            status.put("hdfsConnected", false);
            status.put("hdfsError", e.getMessage());
        }
        // Kafka状态
        status.put("kafkaBootstrapServers", kafkaBootstrapServers);
        List<Map<String, Object>> kafkaTopics = new ArrayList<>();
        String[][] topicDefs = {
            {KafkaConfig.TOPIC_INBOUND, "\u5165\u5e93\u4e8b\u4ef6"},
            {KafkaConfig.TOPIC_OUTBOUND, "\u51fa\u5e93\u4e8b\u4ef6"},
            {KafkaConfig.TOPIC_INVENTORY, "\u5e93\u5b58\u53d8\u66f4\u4e8b\u4ef6"},
            {KafkaConfig.TOPIC_STOCKCHECK, "\u76d8\u70b9\u4e8b\u4ef6"},
            {KafkaConfig.TOPIC_OPERATION_LOG, "\u64cd\u4f5c\u65e5\u5fd7"}
        };
        for (String[] def : topicDefs) {
            Map<String, Object> topic = new LinkedHashMap<>();
            topic.put("name", def[0]);
            topic.put("description", def[1]);
            kafkaTopics.add(topic);
        }
        status.put("kafkaTopics", kafkaTopics);
        status.put("kafkaTopicCount", kafkaTopics.size());
        return Result.success(status);
    }

    @GetMapping("/hbase/inventory")
    public Result<Map<String, String>> queryHBaseInventory(
            @RequestParam Long warehouseId, @RequestParam Long productId, @RequestParam String batchNo) {
        return Result.success(hBaseInventoryService.getInventory(warehouseId, productId, batchNo));
    }

    @GetMapping("/hbase/inventory/scan")
    public Result<List<Map<String, String>>> scanHBaseInventory(@RequestParam Long warehouseId) {
        return Result.success(hBaseInventoryService.scanWarehouseInventory(warehouseId));
    }

    @GetMapping("/hbase/inventory/history")
    public Result<List<String>> getInventoryHistory(
            @RequestParam Long warehouseId, @RequestParam Long productId, @RequestParam String batchNo) {
        return Result.success(hBaseInventoryService.getInventoryHistory(warehouseId, productId, batchNo));
    }

    @GetMapping("/hbase/flows")
    public Result<List<Map<String, String>>> queryRecentFlows(
            @RequestParam(defaultValue = "50") int limit) {
        return Result.success(hBaseFlowService.queryRecentFlows(limit));
    }

    @GetMapping("/hbase/flows/type")
    public Result<List<Map<String, String>>> queryFlowsByType(
            @RequestParam String type, @RequestParam(defaultValue = "50") int limit) {
        return Result.success(hBaseFlowService.queryFlowsByType(type, limit));
    }

    @GetMapping("/hdfs/files")
    public Result<List<Map<String, Object>>> listHdfsFiles(@RequestParam(defaultValue = "/warehouse") String path) {
        List<Map<String, Object>> files = new ArrayList<>();
        if (fileSystem == null) return Result.success(files);
        try {
            Path hdfsPath = new Path(path);
            if (fileSystem.exists(hdfsPath)) {
                FileStatus[] statuses = fileSystem.listStatus(hdfsPath);
                for (FileStatus fs : statuses) {
                    Map<String, Object> file = new LinkedHashMap<>();
                    file.put("path", fs.getPath().toString());
                    file.put("name", fs.getPath().getName());
                    file.put("isDirectory", fs.isDirectory());
                    file.put("size", fs.getLen());
                    file.put("replication", fs.getReplication());
                    file.put("modificationTime", fs.getModificationTime());
                    files.add(file);
                }
            }
        } catch (Exception e) {
            return Result.error("读取HDFS目录失败: " + e.getMessage());
        }
        return Result.success(files);
    }

    @GetMapping("/hdfs/read")
    public Result<String> readHdfsFile(@RequestParam String path) {
        String content = hdfsArchiveService.readArchive(path);
        return content != null ? Result.success(content) : Result.error("文件不存在");
    }
}
