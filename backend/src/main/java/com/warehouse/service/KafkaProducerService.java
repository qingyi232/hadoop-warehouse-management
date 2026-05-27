package com.warehouse.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.warehouse.config.KafkaConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public void sendInboundEvent(String orderNo, Long warehouseId, Long productId,
                                  String batchNo, int quantity, String operator) {
        sendEvent(KafkaConfig.TOPIC_INBOUND, orderNo, Map.of(
                "type", "INBOUND", "orderNo", orderNo,
                "warehouseId", warehouseId, "productId", productId,
                "batchNo", batchNo, "quantity", quantity,
                "operator", operator, "timestamp", System.currentTimeMillis()
        ));
    }

    public void sendOutboundEvent(String orderNo, Long warehouseId, Long productId,
                                   String batchNo, int quantity, String operator) {
        sendEvent(KafkaConfig.TOPIC_OUTBOUND, orderNo, Map.of(
                "type", "OUTBOUND", "orderNo", orderNo,
                "warehouseId", warehouseId, "productId", productId,
                "batchNo", batchNo, "quantity", quantity,
                "operator", operator, "timestamp", System.currentTimeMillis()
        ));
    }

    public void sendInventoryChangeEvent(Long warehouseId, Long productId,
                                          String batchNo, int oldQty, int newQty) {
        sendEvent(KafkaConfig.TOPIC_INVENTORY, warehouseId + "#" + productId, Map.of(
                "type", "INVENTORY_CHANGE",
                "warehouseId", warehouseId, "productId", productId,
                "batchNo", batchNo != null ? batchNo : "",
                "oldQuantity", oldQty, "newQuantity", newQty,
                "timestamp", System.currentTimeMillis()
        ));
    }

    public void sendStockCheckEvent(String checkNo, Long warehouseId, String checkType, String operator) {
        sendEvent(KafkaConfig.TOPIC_STOCKCHECK, checkNo, Map.of(
                "type", "STOCK_CHECK", "checkNo", checkNo,
                "warehouseId", warehouseId, "checkType", checkType,
                "operator", operator, "timestamp", System.currentTimeMillis()
        ));
    }

    public void sendOperationLogEvent(String module, String operation, String operator, long duration) {
        sendEvent(KafkaConfig.TOPIC_OPERATION_LOG, module, Map.of(
                "module", module, "operation", operation,
                "operator", operator != null ? operator : "system",
                "duration", duration, "timestamp", System.currentTimeMillis()
        ));
    }

    private void sendEvent(String topic, String key, Map<String, Object> data) {
        try {
            String json = objectMapper.writeValueAsString(data);
            kafkaTemplate.send(topic, key, json);
            log.debug("Kafka消息发送成功: topic={}, key={}", topic, key);
        } catch (Exception e) {
            log.error("Kafka消息发送失败: topic={}, key={}", topic, key, e);
        }
    }
}
