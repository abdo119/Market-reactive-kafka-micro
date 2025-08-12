package com.example.userservice.init;

import com.example.userservice.entity.User;
import com.example.userservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;

import java.util.Set;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class AdminUserInitializer {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public ApplicationRunner createDefaultAdmin() {
        return args -> userRepository.findByEmail("admin@example.com")
            .hasElement()
            .flatMap(exists -> {
                if (exists) {
                    log.info("Admin user already exists. Skipping creation.");
                    return Mono.empty();
                }
                User admin = new User();
                admin.setEmail("admin@example.com");
                admin.setUsername("admin"); // optional
                admin.setPassword(passwordEncoder.encode("admin123")); // TODO: externalize
                admin.setRole("ROLE_ADMIN");

                return userRepository.save(admin)
                        .doOnSuccess(u -> log.info("✅ Default admin created with email: {}", u.getEmail()))
                        .doOnError(e -> log.error("❌ Failed to create default admin", e));
            })
            .subscribe();
    }
}
