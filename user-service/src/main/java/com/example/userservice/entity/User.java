package com.example.userservice.entity;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    private String id;

    private String username;
    @Indexed(unique = true)
    private String email;
    private String password; // This will be encrypted
    private String role;     // e.g., ROLE_USER, ROLE_ADMIN
}
