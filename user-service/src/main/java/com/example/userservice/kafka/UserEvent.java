package com.example.userservice.kafka;

import lombok.*;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserEvent {
    private String eventType;      // e.g. USER_REGISTERED, USER_UPDATED
    private String userId;
    private Instant occurredAt;
    private Map<String, Object> data; // flexible payload (email, name, etc.)
}
