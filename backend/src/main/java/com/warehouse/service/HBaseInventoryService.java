package com.warehouse.service;

import com.warehouse.entity.Inventory;
import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class HBaseInventoryService {

    private final Connection hbaseConnection;

    public HBaseInventoryService(@org.springframework.lang.Nullable Connection hbaseConnection) {
        this.hbaseConnection = hbaseConnection;
    }

    private static final TableName TABLE_NAME = TableName.valueOf("wms_inventory");
    private static final byte[] CF_INFO = Bytes.toBytes("info");
    private static final byte[] CF_HISTORY = Bytes.toBytes("history");

    private static final byte[] COL_WAREHOUSE_ID = Bytes.toBytes("warehouse_id");
    private static final byte[] COL_LOCATION_ID = Bytes.toBytes("location_id");
    private static final byte[] COL_PRODUCT_ID = Bytes.toBytes("product_id");
    private static final byte[] COL_BATCH_NO = Bytes.toBytes("batch_no");
    private static final byte[] COL_QUANTITY = Bytes.toBytes("quantity");
    private static final byte[] COL_LOCKED_QTY = Bytes.toBytes("locked_quantity");
    private static final byte[] COL_UNIT_PRICE = Bytes.toBytes("unit_price");
    private static final byte[] COL_UPDATE_TIME = Bytes.toBytes("update_time");

    /**
     * 构建RowKey: warehouse_id#sku_id#batch_id
     */
    private String buildRowKey(Long warehouseId, Long productId, String batchNo) {
        return String.format("%06d#%06d#%s", warehouseId, productId, batchNo);
    }

    /**
     * 同步库存数据到HBase (入库/出库后调用)
     */
    public void syncInventory(Inventory inventory) {
        if (hbaseConnection == null) return;
        String rowKey = buildRowKey(inventory.getWarehouseId(), inventory.getProductId(), inventory.getBatchNo());
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Put put = new Put(Bytes.toBytes(rowKey));
            put.addColumn(CF_INFO, COL_WAREHOUSE_ID, Bytes.toBytes(inventory.getWarehouseId().toString()));
            put.addColumn(CF_INFO, COL_LOCATION_ID, Bytes.toBytes(inventory.getLocationId().toString()));
            put.addColumn(CF_INFO, COL_PRODUCT_ID, Bytes.toBytes(inventory.getProductId().toString()));
            put.addColumn(CF_INFO, COL_BATCH_NO, Bytes.toBytes(inventory.getBatchNo()));
            put.addColumn(CF_INFO, COL_QUANTITY, Bytes.toBytes(inventory.getQuantity().toString()));
            put.addColumn(CF_INFO, COL_LOCKED_QTY, Bytes.toBytes(inventory.getLockedQuantity().toString()));
            put.addColumn(CF_INFO, COL_UNIT_PRICE, Bytes.toBytes(inventory.getUnitPrice().toString()));
            put.addColumn(CF_INFO, COL_UPDATE_TIME, Bytes.toBytes(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));

            // 同时写入history列族，记录变更
            String historyCol = "change_" + System.currentTimeMillis();
            String changeInfo = String.format("qty=%d,time=%s", inventory.getQuantity(),
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            put.addColumn(CF_HISTORY, Bytes.toBytes(historyCol), Bytes.toBytes(changeInfo));

            table.put(put);
            log.debug("HBase库存同步成功: rowKey={}", rowKey);
        } catch (IOException e) {
            log.error("HBase库存同步失败: rowKey={}", rowKey, e);
        }
    }

    /**
     * 从HBase查询库存 (实时查询)
     */
    public Map<String, String> getInventory(Long warehouseId, Long productId, String batchNo) {
        if (hbaseConnection == null) return null;
        String rowKey = buildRowKey(warehouseId, productId, batchNo);
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addFamily(CF_INFO);
            Result result = table.get(get);
            if (result.isEmpty()) {
                return null;
            }
            Map<String, String> data = new HashMap<>();
            result.getFamilyMap(CF_INFO).forEach((qualifier, value) ->
                    data.put(Bytes.toString(qualifier), Bytes.toString(value)));
            return data;
        } catch (IOException e) {
            log.error("HBase库存查询失败: rowKey={}", rowKey, e);
            return null;
        }
    }

    /**
     * 原子扣减库存 (出库时使用check-and-put)
     */
    public boolean deductInventory(Long warehouseId, Long productId, String batchNo, int deductQty) {
        if (hbaseConnection == null) return false;
        String rowKey = buildRowKey(warehouseId, productId, batchNo);
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            // 先读取当前库存
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addColumn(CF_INFO, COL_QUANTITY);
            Result result = table.get(get);
            if (result.isEmpty()) {
                log.warn("HBase库存记录不存在: rowKey={}", rowKey);
                return false;
            }
            int currentQty = Integer.parseInt(Bytes.toString(result.getValue(CF_INFO, COL_QUANTITY)));
            if (currentQty < deductQty) {
                log.warn("HBase库存不足: rowKey={}, current={}, deduct={}", rowKey, currentQty, deductQty);
                return false;
            }
            int newQty = currentQty - deductQty;
            Put put = new Put(Bytes.toBytes(rowKey));
            put.addColumn(CF_INFO, COL_QUANTITY, Bytes.toBytes(String.valueOf(newQty)));
            put.addColumn(CF_INFO, COL_UPDATE_TIME, Bytes.toBytes(LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)));
            // check-and-put原子操作
            boolean success = table.checkAndMutate(Bytes.toBytes(rowKey), CF_INFO)
                    .qualifier(COL_QUANTITY)
                    .ifEquals(Bytes.toBytes(String.valueOf(currentQty)))
                    .thenPut(put);
            if (success) {
                // 记录历史
                Put historyPut = new Put(Bytes.toBytes(rowKey));
                String historyCol = "deduct_" + System.currentTimeMillis();
                String changeInfo = String.format("deduct=%d,remain=%d,time=%s", deductQty, newQty,
                        LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                historyPut.addColumn(CF_HISTORY, Bytes.toBytes(historyCol), Bytes.toBytes(changeInfo));
                table.put(historyPut);
            }
            return success;
        } catch (IOException e) {
            log.error("HBase库存扣减失败: rowKey={}", rowKey, e);
            return false;
        }
    }

    /**
     * 扫描仓库下所有库存 (用于盘点)
     */
    public List<Map<String, String>> scanWarehouseInventory(Long warehouseId) {
        List<Map<String, String>> results = new ArrayList<>();
        if (hbaseConnection == null) return results;
        String prefix = String.format("%06d#", warehouseId);
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Scan scan = new Scan();
            scan.setRowPrefixFilter(Bytes.toBytes(prefix));
            scan.addFamily(CF_INFO);
            try (ResultScanner scanner = table.getScanner(scan)) {
                for (Result result : scanner) {
                    Map<String, String> data = new HashMap<>();
                    data.put("rowKey", Bytes.toString(result.getRow()));
                    result.getFamilyMap(CF_INFO).forEach((qualifier, value) ->
                            data.put(Bytes.toString(qualifier), Bytes.toString(value)));
                    results.add(data);
                }
            }
        } catch (IOException e) {
            log.error("HBase仓库库存扫描失败: warehouseId={}", warehouseId, e);
        }
        return results;
    }

    /**
     * 查询库存变更历史
     */
    public List<String> getInventoryHistory(Long warehouseId, Long productId, String batchNo) {
        String rowKey = buildRowKey(warehouseId, productId, batchNo);
        List<String> history = new ArrayList<>();
        if (hbaseConnection == null) return history;
        try (Table table = hbaseConnection.getTable(TABLE_NAME)) {
            Get get = new Get(Bytes.toBytes(rowKey));
            get.addFamily(CF_HISTORY);
            Result result = table.get(get);
            if (!result.isEmpty()) {
                result.getFamilyMap(CF_HISTORY).forEach((qualifier, value) ->
                        history.add(Bytes.toString(qualifier) + "=" + Bytes.toString(value)));
            }
        } catch (IOException e) {
            log.error("HBase库存历史查询失败: rowKey={}", rowKey, e);
        }
        Collections.reverse(history);
        return history;
    }
}
