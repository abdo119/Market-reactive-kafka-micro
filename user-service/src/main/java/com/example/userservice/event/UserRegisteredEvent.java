package com.example.userservice.event;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserRegisteredEvent {
    private String id;
    private String username;
    private String email;
    private String role;
}
