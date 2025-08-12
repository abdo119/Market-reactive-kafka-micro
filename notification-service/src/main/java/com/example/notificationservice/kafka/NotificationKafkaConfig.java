// src/main/java/com/example/notification/kafka/NotificationKafkaConfig.java
package com.example.notificationservice.kafka;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import reactor.kafka.receiver.ReceiverOptions;

import java.util.*;

@Configuration
@EnableConfigurationProperties(NotificationKafkaConfig.KafkaProps.class)
public class NotificationKafkaConfig {

    @Bean
    public ReceiverOptions<String, byte[]> baseReceiverOptions(KafkaProps props) {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, props.getBootstrapServers());
        cfg.put(ConsumerConfig.GROUP_ID_CONFIG, props.getGroupId());
        cfg.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        cfg.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        return ReceiverOptions.<String, byte[]>create(cfg)
                .withKeyDeserializer(new StringDeserializer())
                .withValueDeserializer(new ByteArrayDeserializer());
    }

    @ConfigurationProperties(prefix = "app.kafka")
    public static class KafkaProps {
        private String bootstrapServers;
        private String groupId = "notification-service";
        private Topics topics = new Topics();

        public String getBootstrapServers() { return bootstrapServers; }
        public void setBootstrapServers(String bootstrapServers) { this.bootstrapServers = bootstrapServers; }
        public String getGroupId() { return groupId; }
        public void setGroupId(String groupId) { this.groupId = groupId; }
        public Topics getTopics() { return topics; }
        public void setTopics(Topics topics) { this.topics = topics; }

        public static class Topics {
            private String orders = "orders";
            private String users = "customer-registered";
            private String products = "products";
            public String getOrders() { return orders; }
            public void setOrders(String orders) { this.orders = orders; }
            public String getUsers() { return users; }
            public void setUsers(String users) { this.users = users; }
            public String getProducts() { return products; }
            public void setProducts(String products) { this.products = products; }
        }
    }
}
