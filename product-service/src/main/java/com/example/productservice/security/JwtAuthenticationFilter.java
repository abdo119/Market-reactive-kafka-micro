package com.example.productservice.security;

import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter implements WebFilter {
    private final JwtUtil jwtUtil;

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        String path = exchange.getRequest().getPath().value();

        // allow swagger
        if (path.startsWith("/swagger-ui") || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger-resources") || path.startsWith("/webjars")
                || path.equals("/swagger-ui.html")) {
            return chain.filter(exchange);
        }

        String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (auth == null || !auth.startsWith("Bearer ")) {
            // no token -> let Security kick in and return 401 via entryPoint
            return chain.filter(exchange);
        }

        String token = auth.substring(7);
        if (!jwtUtil.validateToken(token)) {
            return chain.filter(exchange); // will hit 401 by entryPoint
        }
        Claims claims = jwtUtil.extractAllClaims(token);
        // Build Authentication with authorities
        String username = claims.getSubject();
        String userId = claims.get("id", String.class);
        String roleClaim = claims.get("role").toString(); // e.g. "ROLE_ADMIN" or "ADMIN"
        exchange.getAttributes().put("userId", userId);
        exchange.getAttributes().put("role", roleClaim);
        exchange.getAttributes().put("username",  username);
        // Spring's hasRole("ADMIN") expects authority "ROLE_ADMIN"
        String authority = roleClaim.startsWith("ROLE_") ? roleClaim : "ROLE_" + roleClaim;

        Authentication authentication =
                new UsernamePasswordAuthenticationToken(
                        username, null, List.of(new SimpleGrantedAuthority(authority)));

        // put Authentication into reactive context
        return chain.filter(exchange)
                .contextWrite(ReactiveSecurityContextHolder.withAuthentication(authentication));
    }
}
