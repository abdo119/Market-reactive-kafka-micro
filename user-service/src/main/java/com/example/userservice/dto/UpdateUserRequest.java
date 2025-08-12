// src/main/java/com/example/userservice/dto/UpdateUserRequest.java
package com.example.userservice.dto;

import lombok.Data;

@Data
public class UpdateUserRequest {
    private String username;   // optional
    private String email;      // optional (must stay unique)
    private String password;   // optional (re-hashed if present)
    private String role;       // optional (ROLE_USER / ROLE_ADMIN)
}
