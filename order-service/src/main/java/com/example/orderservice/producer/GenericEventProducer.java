package com.example.orderservice.producer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

import java.nio.charset.StandardCharsets;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class GenericEventProducer {
    private final KafkaSender<String, byte[]> sender;
    private final ObjectMapper objectMapper;

    public Mono<Void> send(String topic, String key, Object event, Map<String,String> headers) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(event);
            ProducerRecord<String, byte[]> record = new ProducerRecord<>(topic, key, payload);
            if (headers != null) {
                headers.forEach((k,v) ->
                    record.headers().add(new RecordHeader(k, v.getBytes(StandardCharsets.UTF_8))));
            }
            return sender.send(Mono.just(SenderRecord.create(record, key)))
                    .doOnNext(r -> log.info("Order event sent topic={}, key={}, offset={}",
                            topic, key, r.recordMetadata().offset()))
                    .then();
        } catch (Exception e) {
            return Mono.error(e);
        }
    }

    public Mono<Void> send(String topic, String key, Object event) {
        return send(topic, key, event, Map.of("eventType", event.getClass().getSimpleName()));
    }
}
