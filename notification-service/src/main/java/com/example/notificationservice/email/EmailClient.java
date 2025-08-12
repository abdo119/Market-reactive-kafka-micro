// src/main/java/com/example/notification/notify/EmailClient.java
package com.example.notificationservice.email;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class EmailClient {
    private final WebClient webClient = WebClient.builder().build();

    @Value("${app.notify.email.base-url}")
    private String baseUrl;
    @Value("${app.notify.email.api-key}")
    private String apiKey;
    @Value("${app.notify.email.from}")
    private String from;

    public Mono<Void> send(String to, String subject, String html) {
        return webClient.post()
                .uri(baseUrl + "/send")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-API-KEY", apiKey)
                .bodyValue(new EmailReq(from, to, subject, html))
                .retrieve()
                .bodyToMono(Void.class);
    }

    record EmailReq(String from, String to, String subject, String html) {}
}
