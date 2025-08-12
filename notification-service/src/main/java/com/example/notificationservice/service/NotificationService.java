// src/main/java/com/example/notification/service/NotificationService.java
package com.example.notificationservice.service;

import com.example.notificationservice.dto.OrderPlacedEvent;
import com.example.notificationservice.dto.ProductEvent;
import com.example.notificationservice.dto.UserRegisteredEvent;
import com.example.notificationservice.email.RichMailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {
    private final RichMailService email;

    private final String myEmail = "abdelrahmn.ahmed119@gmail.com";

    public Mono<Void> onUserRegistered(UserRegisteredEvent e) {
        String subject = "Welcome, " + e.getUsername() + "!";
        String html = """
                <h2>Welcome to the shop, %s!</h2>
                <p>Your account is ready. Role: %s</p>
                """.formatted(e.getUsername(), e.getRole());
        // If you don’t have phone numbers yet, skip sms
        return email.sendHtml(myEmail,subject, html)
                .doOnSuccess(v -> log.info("Sent welcome email to {}", e.getEmail()))
                .onErrorResume(ex -> {
                    log.error("Email failed for {}: {}", e.getEmail(), ex.toString());
                    return Mono.empty();
                });
    }

    public Mono<Void> onOrderPlaced(OrderPlacedEvent e, String buyerEmail) {
        String subject = "Order " + e.getOrderId() + " placed";
        StringBuilder body = new StringBuilder("<h3>Thanks for your order!</h3><ul>");
        e.getItems().forEach(it -> body.append("<li>")
                .append(it.getProductName()).append(" x ").append(it.getQuantity())
                .append(" = ").append(it.getLineTotal()).append("</li>"));
        body.append("</ul><p>Total: ").append(e.getTotal()).append("</p>");
        return email.sendHtml(myEmail, subject, body.toString())
                .then();
    }

    public Mono<Void> onProductEvent(ProductEvent e) {
        // Example: admin digest or seller notification
        String subject = "Product " + e.getType() + ": " + e.getProductName();
        String html = """
                <p>Product ID: %s</p>
                <p>Name: %s</p>
                <p>Cost: %s</p>
                """.formatted(e.getId(), e.getProductName(), e.getCost());
        return email.sendHtml(myEmail, subject, html).then();
    }
}
