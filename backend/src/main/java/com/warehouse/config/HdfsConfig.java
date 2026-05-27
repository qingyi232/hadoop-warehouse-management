package com.warehouse.config;

import lombok.extern.slf4j.Slf4j;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PreDestroy;
import java.io.IOException;
import java.net.URI;

@Slf4j
@Configuration
public class HdfsConfig {

    @Value("${hadoop.hdfs.uri}")
    private String hdfsUri;

    @Value("${hadoop.hdfs.user}")
    private String hdfsUser;

    private FileSystem fileSystem;

    @Bean
    public FileSystem fileSystem() {
        try {
            org.apache.hadoop.conf.Configuration config = new org.apache.hadoop.conf.Configuration();
            config.set("fs.defaultFS", hdfsUri);
            config.set("dfs.replication", "2");
            fileSystem = FileSystem.get(URI.create(hdfsUri), config, hdfsUser);
            log.info("HDFS文件系统连接成功: {}", hdfsUri);
            initDirectories(fileSystem);
            return fileSystem;
        } catch (Exception e) {
            log.warn("HDFS连接失败，将以无HDFS模式运行: {}", e.getMessage());
            return null;
        }
    }

    private void initDirectories(FileSystem fs) {
        String[] dirs = {
            "/warehouse/archive/inbound",
            "/warehouse/archive/outbound",
            "/warehouse/archive/stockcheck",
            "/warehouse/reports/daily",
            "/warehouse/reports/weekly",
            "/warehouse/reports/monthly",
            "/warehouse/logs"
        };
        try {
            for (String dir : dirs) {
                Path path = new Path(dir);
                if (!fs.exists(path)) {
                    fs.mkdirs(path);
                    log.info("HDFS目录创建成功: {}", dir);
                }
            }
        } catch (IOException e) {
            log.error("初始化HDFS目录失败", e);
        }
    }

    @PreDestroy
    public void close() {
        if (fileSystem != null) {
            try {
                fileSystem.close();
                log.info("HDFS连接已关闭");
            } catch (IOException e) {
                log.error("关闭HDFS连接失败", e);
            }
        }
    }
}
