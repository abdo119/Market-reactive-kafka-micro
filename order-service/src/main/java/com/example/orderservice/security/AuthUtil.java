package com.example.orderservice.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

public final class AuthUtil {

    // Immutable record to hold user context
    public record UserCtx(String userId, String username, String role) {
        public boolean isAdmin() {
            return "ROLE_ADMIN".equals(role);
        }
    }

    /**
     * Get just the current user's ID
     */
    public static Mono<String> currentUserId(ServerWebExchange exchange) {
        return currentUser(exchange).map(UserCtx::userId);
    }

    /**
     * Get the full current user context (id, username, role)
     */
    public static Mono<UserCtx> currentUser(ServerWebExchange exchange) {
        return ReactiveSecurityContextHolder.getContext()
                .map(ctx -> (Authentication) ctx.getAuthentication())
                .flatMap(auth -> {
                    String username = auth.getName();
                    String role = auth.getAuthorities().stream()
                            .findFirst()
                            .map(Object::toString)
                            .orElse("ROLE_USER");

                    // You can adjust this depending on how your JwtAuthenticationFilter stores the userId
                    // If your JWT contains "id" as a claim and you stored it in Authentication details:
                    String userId =  exchange.getAttribute("userId");

                    return Mono.just(new UserCtx(userId, username, role));
                });
    }
}
