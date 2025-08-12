// src/main/java/com/example/userservice/event/UserUpdatedEvent.java
package com.example.userservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserUpdatedEvent {
    private String id;
    private String username;
    private String email;
    private String role;
}
