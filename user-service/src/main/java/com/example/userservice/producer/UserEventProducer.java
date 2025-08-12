package com.example.userservice.producer;

import com.example.userservice.dto.UserUpdatedEvent;
import com.example.userservice.event.UserRegisteredEvent;
import com.example.userservice.kafka.UserKafkaConfig;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import reactor.kafka.sender.KafkaSender;
import reactor.kafka.sender.SenderRecord;

@Component()
@RequiredArgsConstructor
public class UserEventProducer {

    private final KafkaSender<String, byte[]> sender;
    private final UserKafkaConfig.KafkaProps props;
    private final ObjectMapper mapper = new ObjectMapper();

    public void sendUserRegisteredEvent(UserRegisteredEvent event) {
        send(event.getId(), event);
    }

    public void sendUserUpdatedEvent(UserUpdatedEvent event) {
        send(event.getId(), event);
    }

    private void send(String key, Object payload) {
        Mono.fromCallable(() -> mapper.writeValueAsBytes(payload))
                .flatMap(bytes -> {
                    var record = new ProducerRecord<>(props.getTopics().getUsers(), key, bytes);
                    return sender.send(Mono.just(SenderRecord.create(record, null))).then();
                })
                .subscribe(); // fire-and-forget; or return Mono<Void> if you prefer
    }
}
