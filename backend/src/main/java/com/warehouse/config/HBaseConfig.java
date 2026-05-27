package com.warehouse.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.hbase.HBaseConfiguration;
import org.apache.hadoop.hbase.TableName;
import org.apache.hadoop.hbase.client.*;
import org.apache.hadoop.hbase.util.Bytes;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PreDestroy;
import java.io.IOException;

@Slf4j
@Configuration
public class HBaseConfig {

    @Value("${hbase.zookeeper.quorum}")
    private String zkQuorum;

    @Value("${hbase.zookeeper.port}")
    private String zkPort;

    private Connection connection;

    @Bean
    public org.apache.hadoop.conf.Configuration hbaseConfiguration() {
        org.apache.hadoop.conf.Configuration config = HBaseConfiguration.create();
        config.set("hbase.zookeeper.quorum", zkQuorum);
        config.set("hbase.zookeeper.property.clientPort", zkPort);
        config.setInt("hbase.client.retries.number", 3);
        config.setInt("hbase.client.pause", 1000);
        config.setInt("zookeeper.session.timeout", 5000);
        config.setInt("zookeeper.recovery.retry", 1);
        config.setInt("hbase.rpc.timeout", 5000);
        config.setInt("hbase.client.operation.timeout", 5000);
        return config;
    }

    @Bean
    public Connection hbaseConnection(org.apache.hadoop.conf.Configuration config) {
        try {
            java.util.concurrent.Future<Connection> future = java.util.concurrent.Executors.newSingleThreadExecutor()
                    .submit(() -> ConnectionFactory.createConnection(config));
            connection = future.get(10, java.util.concurrent.TimeUnit.SECONDS);
            log.info("HBase连接创建成功");
            initTables(connection);
            return connection;
        } catch (java.util.concurrent.TimeoutException e) {
            log.warn("HBase连接超时(10s)，将以无HBase模式运行");
            return null;
        } catch (Exception e) {
            log.warn("HBase连接失败，将以无HBase模式运行: {}", e.getMessage());
            return null;
        }
    }

    private void initTables(Connection conn) {
        try (Admin admin = conn.getAdmin()) {
            // 库存表 wms_inventory: info列族(实时数据), history列族(变更记录)
            TableName inventoryTable = TableName.valueOf("wms_inventory");
            if (!admin.tableExists(inventoryTable)) {
                TableDescriptorBuilder builder = TableDescriptorBuilder.newBuilder(inventoryTable);
                builder.setColumnFamily(ColumnFamilyDescriptorBuilder.newBuilder(Bytes.toBytes("info")).setMaxVersions(1).build());
                builder.setColumnFamily(ColumnFamilyDescriptorBuilder.newBuilder(Bytes.toBytes("history")).setMaxVersions(100).build());
                admin.createTable(builder.build());
                log.info("HBase表 wms_inventory 创建成功");
            }
            // 操作流水表 wms_operation_flow: detail列族
            TableName flowTable = TableName.valueOf("wms_operation_flow");
            if (!admin.tableExists(flowTable)) {
                TableDescriptorBuilder builder = TableDescriptorBuilder.newBuilder(flowTable);
                builder.setColumnFamily(ColumnFamilyDescriptorBuilder.newBuilder(Bytes.toBytes("detail")).setMaxVersions(1).build());
                admin.createTable(builder.build());
                log.info("HBase表 wms_operation_flow 创建成功");
            }
        } catch (IOException e) {
            log.error("初始化HBase表失败", e);
        }
    }

    @PreDestroy
    public void close() {
        if (connection != null && !connection.isClosed()) {
            try {
                connection.close();
                log.info("HBase连接已关闭");
            } catch (IOException e) {
                log.error("关闭HBase连接失败", e);
            }
        }
    }
}
