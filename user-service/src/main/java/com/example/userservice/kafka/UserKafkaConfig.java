package com.example.userservice.kafka;// src/main/java/com/example/userservice/config/UserKafkaConfig.java

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.*;
import reactor.kafka.receiver.KafkaReceiver;
import reactor.kafka.receiver.ReceiverOptions;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderOptions;

import java.util.*;

@Configuration
@EnableConfigurationProperties(UserKafkaConfig.KafkaProps.class)
public class UserKafkaConfig {

    @Bean
    public SenderOptions<String, byte[]> userSenderOptions(KafkaProps props) {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, props.getBootstrapServers());
        cfg.put(ProducerConfig.ACKS_CONFIG, "all");
        cfg.put(ProducerConfig.LINGER_MS_CONFIG, 5);
        cfg.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 1);

        return SenderOptions.<String, byte[]>create(cfg)
                .withKeySerializer(new StringSerializer())
                .withValueSerializer(new ByteArraySerializer());
    }

    @Bean
    public KafkaSender<String, byte[]> userKafkaSender(SenderOptions<String, byte[]> userSenderOptions) {
        return KafkaSender.create(userSenderOptions);
    }

    // Optional consumer base (only if you need it later)
    @Bean
    public ReceiverOptions<String, byte[]> userBaseReceiverOptions(KafkaProps props) {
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
        private String groupId = "user-service";
        private Topics topics = new Topics();

        public String getBootstrapServers() { return bootstrapServers; }
        public void setBootstrapServers(String bootstrapServers) { this.bootstrapServers = bootstrapServers; }
        public String getGroupId() { return groupId; }
        public void setGroupId(String groupId) { this.groupId = groupId; }
        public Topics getTopics() { return topics; }
        public void setTopics(Topics topics) { this.topics = topics; }

        public static class Topics {
            private String users = "users";
            public String getUsers() { return users; }
            public void setUsers(String users) { this.users = users; }
        }
    }
}
