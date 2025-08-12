package com.example.userservice.controller;

import com.example.userservice.dto.*;
import com.example.userservice.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    @PostMapping("/register")
    public Mono<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public Mono<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public Mono<UserResponseDTO> me(Authentication authentication) {
        String email = (String) authentication.getPrincipal(); // comes from JwtAuthenticationFilter
        return authService.me(email);
    }
    @PutMapping("/{id}")
    public Mono<UserResponseDTO> update(@PathVariable String id, @RequestBody UpdateUserRequest req) {
        return authService.update(id, req);
    }

}
