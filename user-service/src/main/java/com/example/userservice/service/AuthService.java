// src/main/java/com/example/userservice/service/AuthService.java
package com.example.userservice.service;

import com.example.userservice.dto.*;
import com.example.userservice.entity.User;
import com.example.userservice.event.UserRegisteredEvent;
import com.example.userservice.exception.*;
import com.example.userservice.producer.UserEventProducer;
import com.example.userservice.repository.UserRepository;
import com.example.userservice.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;

    private final UserEventProducer eventProducer;
    public Mono<AuthResponse> register(RegisterRequest request) {
        return userRepository.existsByEmail(request.getEmail())
                .flatMap(exists -> {
                    if (exists) return Mono.error(new BadRequestException("user.email.exists"));

                    User user = User.builder()
                            .username(request.getUsername())
                            .email(request.getEmail())
                            .password(passwordEncoder.encode(request.getPassword()))
                            .role("ROLE_USER")
                            .build();

                    return userRepository.save(user)
                            .doOnNext(saved -> eventProducer.sendUserRegisteredEvent(
                                    new UserRegisteredEvent(saved.getId(), saved.getUsername(), saved.getEmail(), saved.getRole())
                            ))
                            .map(saved -> new AuthResponse(jwtUtil.generateToken(saved)));
                });
    }

    public Mono<AuthResponse> login(AuthRequest request) {
        return userRepository.findByEmail(request.getEmail())
                .switchIfEmpty(Mono.error(new NotFoundException("user.not.found")))
                .flatMap(user -> {
                    if (passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.just(new AuthResponse(jwtUtil.generateToken(user)));
                    }
                    return Mono.error(new UnauthorizedException("user.invalid.credentials"));
                });
    }

    public Mono<UserResponseDTO> me(String email) {
        return userRepository.findByEmail(email)
                .map(user -> new UserResponseDTO(user.getId(), user.getUsername(), user.getEmail(), user.getRole()));
    }

    // ---------- NEW: update ----------
    public Mono<UserResponseDTO> update(String userId, UpdateUserRequest req) {
        return userRepository.findById(userId)
                .switchIfEmpty(Mono.error(new NotFoundException("user.not.found")))
                // if email is changing, enforce uniqueness
                .flatMap(existing -> {
                    if (req.getEmail() != null && !req.getEmail().equalsIgnoreCase(existing.getEmail())) {
                        return userRepository.existsByEmail(req.getEmail())
                                .flatMap(exists -> {
                                    if (exists) return Mono.error(new BadRequestException("user.email.exists"));
                                    return Mono.just(existing);
                                });
                    }
                    return Mono.just(existing);
                })
                .flatMap(existing -> {
                    if (req.getUsername() != null && !req.getUsername().isBlank()) {
                        existing.setUsername(req.getUsername());
                    }
                    if (req.getEmail() != null && !req.getEmail().isBlank()) {
                        existing.setEmail(req.getEmail());
                    }
                    if (req.getPassword() != null && !req.getPassword().isBlank()) {
                        existing.setPassword(passwordEncoder.encode(req.getPassword()));
                    }
                    if (req.getRole() != null && !req.getRole().isBlank()) {
                        // Expect roles like ROLE_USER / ROLE_ADMIN
                        existing.setRole(req.getRole().startsWith("ROLE_") ? req.getRole() : "ROLE_" + req.getRole());
                    }

                    return userRepository.save(existing)
                            .doOnNext(saved -> eventProducer.sendUserUpdatedEvent(
                                    new UserUpdatedEvent(saved.getId(), saved.getUsername(), saved.getEmail(), saved.getRole())
                            ));
                })
                .map(saved -> new UserResponseDTO(saved.getId(), saved.getUsername(), saved.getEmail(), saved.getRole()));
    }
}
