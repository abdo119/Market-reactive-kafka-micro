package com.example.notificationservice.email;

import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class RichMailService {
    private final JavaMailSender mailSender;
    @Value("${app.notify.email.from}")
    private String from;

    public Mono<Void> sendHtml(String to, String subject, String html) {
        return Mono.fromRunnable(() -> {
            try {
                var mime = mailSender.createMimeMessage();
                var helper = new MimeMessageHelper(mime, true, StandardCharsets.UTF_8.name());
                helper.setTo(to);
                helper.setSubject(subject);
                helper.setText(html, true);
                mailSender.send(mime); // blocking
            } catch (MessagingException e) {
                throw new RuntimeException(e);
            }
        }).subscribeOn(Schedulers.boundedElastic()).then();
    }


}
