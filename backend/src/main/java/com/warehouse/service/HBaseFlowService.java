package com.warehouse.service;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class HBaseFlowService {

    private final Connection hbaseConnection;

    public HBaseFlowService(@org.springframework.lang.Nullable Connection hbaseConnection) {
        this.hbaseConnection = hbaseConnection;
    }

    private static final TableName TABLE_NAME = TableName.valueOf("wms_operation_flow");
    private static final byte[] CF_DETAIL = Bytes.toBytes("detail");

    /**
     * RowKey: reverse_timestamp#operation_id (按时间倒序排列，最新的在前)
     */
    private String buildRowKey(String operationId) {
        long reverseTs = Long.MAX_VALUE - System.currentTimeMillis();
        return String.format("%019d#%s", reverseTs, operationId);
    }

    /**
     * 记录入库流水
     */
    public void recordInboundFlow(String orderNo, Long warehouseId, Long productId,
                                   String batchNo, int quantity, String operator) {
        String operationId = "IN_" + orderNo + "_" + System.currentTimeMillis();
        writeFlow(operationId, "INBOUND", orderNo, warehouseId, productId, batchNo, quantity, operator);
    }

    /**
     * 记录出库流水
     */
    public void recordOutboundFlow(String orderNo, Long warehouseId, Long productId,
                                    String batchNo, int quantity, String operator) {
        String operationId = "OUT_" + orderNo + "_" + System.currentTimeMillis();
        writeFlow(operationId, "OUTBOUND", orderNo, warehouseId, productId, batchNo, quantity, operator);
    }

    /**
     * 记录盘点流水
     */
    public void recordStockCheckFlow(String checkNo, Long warehouseId, Long productId,
                                      int systemQty, int actualQty, String operator) {
        if (hbaseConnection == null) return;
        String operationId = "CHK_" + checkNo + "_" + System.currentTimeMillis();
        String rowKey = buildRowKey(operationId);
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Put put = new Put(Bytes.toBytes(rowKey));
            put.addColumn(CF_DETAIL, Bytes.toBytes("operation_type"), Bytes.toBytes("STOCK_CHECK"));
            put.addColumn(CF_DETAIL, Bytes.toBytes("order_no"), Bytes.toBytes(checkNo));
            put.addColumn(CF_DETAIL, Bytes.toBytes("warehouse_id"), Bytes.toBytes(warehouseId.toString()));
            put.addColumn(CF_DETAIL, Bytes.toBytes("product_id"), Bytes.toBytes(productId.toString()));
            put.addColumn(CF_DETAIL, Bytes.toBytes("system_quantity"), Bytes.toBytes(String.valueOf(systemQty)));
            put.addColumn(CF_DETAIL, Bytes.toBytes("actual_quantity"), Bytes.toBytes(String.valueOf(actualQty)));
            put.addColumn(CF_DETAIL, Bytes.toBytes("diff_quantity"), Bytes.toBytes(String.valueOf(actualQty - systemQty)));
            put.addColumn(CF_DETAIL, Bytes.toBytes("operator"), Bytes.toBytes(operator));
            put.addColumn(CF_DETAIL, Bytes.toBytes("timestamp"),
                    Bytes.toBytes(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            table.put(put);
            log.debug("HBase盘点流水记录成功: rowKey={}", rowKey);
        } catch (IOException e) {
            log.error("HBase盘点流水记录失败", e);
        }
    }

    private void writeFlow(String operationId, String type, String orderNo,
                            Long warehouseId, Long productId, String batchNo,
                            int quantity, String operator) {
        if (hbaseConnection == null) return;
        String rowKey = buildRowKey(operationId);
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Put put = new Put(Bytes.toBytes(rowKey));
            put.addColumn(CF_DETAIL, Bytes.toBytes("operation_type"), Bytes.toBytes(type));
            put.addColumn(CF_DETAIL, Bytes.toBytes("operation_id"), Bytes.toBytes(operationId));
            put.addColumn(CF_DETAIL, Bytes.toBytes("order_no"), Bytes.toBytes(orderNo));
            put.addColumn(CF_DETAIL, Bytes.toBytes("warehouse_id"), Bytes.toBytes(warehouseId.toString()));
            put.addColumn(CF_DETAIL, Bytes.toBytes("product_id"), Bytes.toBytes(productId.toString()));
            put.addColumn(CF_DETAIL, Bytes.toBytes("batch_no"), Bytes.toBytes(batchNo != null ? batchNo : ""));
            put.addColumn(CF_DETAIL, Bytes.toBytes("quantity"), Bytes.toBytes(String.valueOf(quantity)));
            put.addColumn(CF_DETAIL, Bytes.toBytes("operator"), Bytes.toBytes(operator));
            put.addColumn(CF_DETAIL, Bytes.toBytes("timestamp"),
                    Bytes.toBytes(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))));
            table.put(put);
            log.debug("HBase操作流水记录成功: type={}, rowKey={}", type, rowKey);
        } catch (IOException e) {
            log.error("HBase操作流水记录失败: type={}", type, e);
        }
    }

    /**
     * 查询最近的操作流水 (按时间倒序，RowKey天然支持)
     */
    public List<Map<String, String>> queryRecentFlows(int limit) {
        List<Map<String, String>> flows = new ArrayList<>();
        if (hbaseConnection == null) return flows;
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Scan scan = new Scan();
            scan.addFamily(CF_DETAIL);
            scan.setLimit(limit);
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (Result result : scanner) {
                    Map<String, String> flow = new HashMap<>();
                    flow.put("rowKey", Bytes.toString(result.getRow()));
                    result.getFamilyMap(CF_DETAIL).forEach((qualifier, value) ->
                            flow.put(Bytes.toString(qualifier), Bytes.toString(value)));
                    flows.add(flow);
                }
            }
        } catch (IOException e) {
            log.error("HBase查询最近流水失败", e);
        }
        return flows;
    }

    /**
     * 按类型查询流水
     */
    public List<Map<String, String>> queryFlowsByType(String operationType, int limit) {
        List<Map<String, String>> flows = new ArrayList<>();
        if (hbaseConnection == null) return flows;
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Scan scan = new Scan();
            scan.addFamily(CF_DETAIL);
            scan.setLimit(limit * 3);
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (Result result : scanner) {
                    byte[] typeValue = result.getValue(CF_DETAIL, Bytes.toBytes("operation_type"));
                    if (typeValue != null && operationType.equals(Bytes.toString(typeValue))) {
                        Map<String, String> flow = new HashMap<>();
                        flow.put("rowKey", Bytes.toString(result.getRow()));
                        result.getFamilyMap(CF_DETAIL).forEach((qualifier, value) ->
                                flow.put(Bytes.toString(qualifier), Bytes.toString(value)));
                        flows.add(flow);
                        if (flows.size() >= limit) break;
                    }
                }
            }
        } catch (IOException e) {
            log.error("HBase按类型查询流水失败: type={}", operationType, e);
        }
        return flows;
    }
}
