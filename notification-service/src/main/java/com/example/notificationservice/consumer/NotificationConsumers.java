package com.example.notificationservice.consumer;// src/main/java/com/example/notification/kafka/NotificationConsumers.java

import com.example.notificationservice.dto.OrderPlacedEvent;
import com.example.notificationservice.dto.ProductEvent;
import com.example.notificationservice.dto.UserRegisteredEvent;
import com.example.notificationservice.kafka.NotificationKafkaConfig;
import com.example.notificationservice.service.NotificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Mono;
import reactor.kafka.receiver.*;

import java.nio.charset.StandardCharsets;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificationConsumers {

    private final ReceiverOptions<String, byte[]> baseReceiverOptions;
    private final NotificationKafkaConfig.KafkaProps props;
    private final NotificationService notificationService;

    private final ObjectMapper om = new ObjectMapper().registerModule(new JavaTimeModule());

    private Disposable userSub;
    private Disposable orderSub;
    private Disposable productSub;

    @PostConstruct
    public void start() {
        userSub = createReceiver(Set.of(props.getTopics().getUsers()))
                .receive()
                .concatMap(this::handleUser)
                .onErrorContinue((ex, o) -> log.error("User stream error: {}", ex.toString()))
                .subscribe();

        orderSub = createReceiver(Set.of(props.getTopics().getOrders()))
                .receive()
                .concatMap(this::handleOrder)
                .onErrorContinue((ex, o) -> log.error("Order stream error: {}", ex.toString()))
                .subscribe();

        productSub = createReceiver(Set.of(props.getTopics().getProducts()))
                .receive()
                .concatMap(this::handleProduct)
                .onErrorContinue((ex, o) -> log.error("Product stream error: {}", ex.toString()))
                .subscribe();

        log.info("Notification consumers started.");
    }

    @PreDestroy
    public void stop() {
        if (userSub != null) userSub.dispose();
        if (orderSub != null) orderSub.dispose();
        if (productSub != null) productSub.dispose();
    }

    private KafkaReceiver<String, byte[]> createReceiver(Set<String> topics) {
        return KafkaReceiver.create(baseReceiverOptions.subscription(topics));
    }

    /* ---------- Handlers ---------- */

    private Mono<Void> handleUser(ReceiverRecord<String, byte[]> rec) {
        return Mono.defer(() -> {
            try {
                UserRegisteredEvent e = om.readValue(rec.value(), UserRegisteredEvent.class);
                log.info("⬅ user event: {}", e);
                return notificationService.onUserRegistered(e)
                        .then(ack(rec));
            } catch (Exception ex) {
                log.error("Failed to parse user event", ex);
                return ack(rec); // or send to DLQ
            }
        });
    }

    private Mono<Void> handleOrder(ReceiverRecord<String, byte[]> rec) {
        return Mono.defer(() -> {
            try {
                OrderPlacedEvent e = om.readValue(rec.value(), OrderPlacedEvent.class);
                log.info("⬅ order event: {}", e.getOrderId());
                // You may need to resolve buyer email from a user profile store (or include it in event)
                String buyerEmail = rec.headers().lastHeader("buyerEmail") != null
                        ? new String(rec.headers().lastHeader("buyerEmail").value(), StandardCharsets.UTF_8)
                        : "buyer@unknown.local";
                return notificationService.onOrderPlaced(e, buyerEmail)
                        .then(ack(rec));
            } catch (Exception ex) {
                log.error("Failed to parse order event", ex);
                return ack(rec);
            }
        });
    }

    private Mono<Void> handleProduct(ReceiverRecord<String, byte[]> rec) {
        return Mono.defer(() -> {
            try {
                ProductEvent e = om.readValue(rec.value(), ProductEvent.class);
                log.info("⬅ product event: {} {}", e.getType(), e.getId());
                return notificationService.onProductEvent(e).then(ack(rec));
            } catch (Exception ex) {
                log.error("Failed to parse product event", ex);
                return ack(rec);
            }
        });
    }

    private Mono<Void> ack(ReceiverRecord<String, byte[]> rec) {
        return Mono.fromRunnable(() -> rec.receiverOffset().acknowledge());
    }
}
