package com.example.productservice.producer;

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

    /**
     * Send any POJO as JSON to a topic with a key.
     */
    public Mono<Void> send(String topic, String key, Object event) {
        return send(topic, key, event, Map.of(
                "eventType", event.getClass().getSimpleName()
        ));
    }

    /**
     * Send with extra headers (all String->String).
     */
    public Mono<Void> send(String topic, String key, Object event, Map<String, String> headers) {
        try {
            byte[] payload = objectMapper.writeValueAsBytes(event);

            ProducerRecord<String, byte[]> record = new ProducerRecord<>(topic, key, payload);
            // add headers
            if (headers != null) {
                headers.forEach((hKey, hVal) ->
                        record.headers().add(new RecordHeader(hKey, hVal.getBytes(StandardCharsets.UTF_8))));
            }

            return sender.send(Mono.just(SenderRecord.create(record, key)))
                    .doOnNext(res -> log.info("Kafka sent topic={}, key={}, offset={}",
                            topic, key, res.recordMetadata().offset()))
                    .then();
        } catch (Exception e) {
            return Mono.error(e);
        }
    }
}
