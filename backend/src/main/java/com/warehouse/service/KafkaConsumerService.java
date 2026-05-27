package com.warehouse.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouse.config.KafkaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final HBaseFlowService hBaseFlowService;
    private final HBaseInventoryService hBaseInventoryService;
    private final HdfsArchiveService hdfsArchiveService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = KafkaConfig.TOPIC_INBOUND, groupId = "warehouse-group")
    public void consumeInbound(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String orderNo = node.get("orderNo").asText();
            Long warehouseId = node.get("warehouseId").asLong();
            Long productId = node.get("productId").asLong();
            String batchNo = node.get("batchNo").asText();
            int quantity = node.get("quantity").asInt();
            String operator = node.get("operator").asText();

            // 写入HBase操作流水表
            hBaseFlowService.recordInboundFlow(orderNo, warehouseId, productId, batchNo, quantity, operator);
            log.info("Kafka入库消息消费成功: orderNo={}, product={}, qty={}", orderNo, productId, quantity);
        } catch (Exception e) {
            log.error("Kafka入库消息消费失败: {}", message, e);
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_OUTBOUND, groupId = "warehouse-group")
    public void consumeOutbound(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            String orderNo = node.get("orderNo").asText();
            Long warehouseId = node.get("warehouseId").asLong();
            Long productId = node.get("productId").asLong();
            String batchNo = node.get("batchNo").asText();
            int quantity = node.get("quantity").asInt();
            String operator = node.get("operator").asText();

            // 写入HBase操作流水表
            hBaseFlowService.recordOutboundFlow(orderNo, warehouseId, productId, batchNo, quantity, operator);
            log.info("Kafka出库消息消费成功: orderNo={}, product={}, qty={}", orderNo, productId, quantity);
        } catch (Exception e) {
            log.error("Kafka出库消息消费失败: {}", message, e);
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_INVENTORY, groupId = "warehouse-group")
    public void consumeInventoryChange(String message) {
        try {
            JsonNode node = objectMapper.readTree(message);
            Long warehouseId = node.get("warehouseId").asLong();
            Long productId = node.get("productId").asLong();
            int oldQty = node.get("oldQuantity").asInt();
            int newQty = node.get("newQuantity").asInt();
            log.info("Kafka库存变更消息消费: warehouse={}, product={}, {}→{}", warehouseId, productId, oldQty, newQty);
        } catch (Exception e) {
            log.error("Kafka库存变更消息消费失败: {}", message, e);
        }
    }

    @KafkaListener(topics = KafkaConfig.TOPIC_OPERATION_LOG, groupId = "warehouse-group")
    public void consumeOperationLog(String message) {
        try {
            // 操作日志写入HDFS归档
            hdfsArchiveService.archiveOperationLog(message);
            log.debug("Kafka操作日志消息归档到HDFS");
        } catch (Exception e) {
            log.error("Kafka操作日志消息消费失败: {}", message, e);
        }
    }
}
