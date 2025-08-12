package com.example.userservice.config;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.web.server.SecurityWebFiltersOrder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component

public class TokenCaptureFilter implements WebFilter {

  public static final String CTX_KEY = "jwtToken";

  @Override
  public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
    String auth = exchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
    if (auth != null && auth.startsWith("Bearer ")) {
      String token = auth.substring(7);
      // store token in Reactor Context so downstream Feign can read it
      return chain.filter(exchange).contextWrite(ctx -> ctx.put(CTX_KEY, token));
    }
    return chain.filter(exchange);
  }
}
