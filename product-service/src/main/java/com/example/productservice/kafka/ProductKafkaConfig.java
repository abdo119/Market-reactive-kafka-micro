package com.example.productservice.kafka;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.*;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.kafka.receiver.ReceiverOptions;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderOptions;

import java.util.HashMap;
import java.util.Map;

@Configuration
@EnableConfigurationProperties(ProductKafkaConfig.KafkaProps.class)
public class ProductKafkaConfig {

    @Bean
    public SenderOptions<String, byte[]> productSenderOptions(KafkaProps props) {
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
    public KafkaSender<String, byte[]> productKafkaSender(SenderOptions<String, byte[]> productSenderOptions) {
        return KafkaSender.create(productSenderOptions);
    }

    // Optional base consumer options (handy for future listeners)
    @Bean
    public ReceiverOptions<String, byte[]> productBaseReceiverOptions(KafkaProps props) {
        Map<String, Object> cfg = new HashMap<>();
        cfg.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, props.getBootstrapServers());
        cfg.put(ConsumerConfig.GROUP_ID_CONFIG, props.getGroupId());
        cfg.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        cfg.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);

        return ReceiverOptions.<String, byte[]>create(cfg)
                .withKeyDeserializer(new StringDeserializer())
                .withValueDeserializer(new ByteArrayDeserializer());
    }

    @Data
    @ConfigurationProperties(prefix = "app.kafka")
    public static class KafkaProps {
        private String bootstrapServers;
        private String groupId = "product-service";
        private Topics topics = new Topics();

        @Data
        public static class Topics {
            /** Topic for product domain events */
            private String products = "product-events";

        }
    }
}
