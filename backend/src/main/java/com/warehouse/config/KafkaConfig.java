package com.warehouse.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    public static final String TOPIC_INBOUND = "warehouse-inbound";
    public static final String TOPIC_OUTBOUND = "warehouse-outbound";
    public static final String TOPIC_INVENTORY = "warehouse-inventory";
    public static final String TOPIC_STOCKCHECK = "warehouse-stockcheck";
    public static final String TOPIC_OPERATION_LOG = "warehouse-operation-log";

    @Bean
    public NewTopic inboundTopic() {
        return TopicBuilder.name(TOPIC_INBOUND).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic outboundTopic() {
        return TopicBuilder.name(TOPIC_OUTBOUND).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic inventoryTopic() {
        return TopicBuilder.name(TOPIC_INVENTORY).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic stockcheckTopic() {
        return TopicBuilder.name(TOPIC_STOCKCHECK).partitions(3).replicas(1).build();
    }

    @Bean
    public NewTopic operationLogTopic() {
        return TopicBuilder.name(TOPIC_OPERATION_LOG).partitions(3).replicas(1).build();
    }
}
