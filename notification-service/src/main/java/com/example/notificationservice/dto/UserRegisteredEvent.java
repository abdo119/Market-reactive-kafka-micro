package com.example.notificationservice.dto;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class UserRegisteredEvent {
    private String id;
    private String username;
    private String email;
    private String role; // e.g. ROLE_USER
}
