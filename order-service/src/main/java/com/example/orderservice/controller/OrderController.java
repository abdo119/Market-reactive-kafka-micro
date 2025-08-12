package com.example.orderservice.controller;

import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.OrderResponse;
import com.example.orderservice.model.OrderStatus;
import com.example.orderservice.security.AuthUtil;
import com.example.orderservice.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER')")

    public Mono<OrderResponse> create(ServerWebExchange exchange,@Valid @RequestBody CreateOrderRequest req) {
        return AuthUtil.currentUserId(exchange)
                .flatMap(userId -> orderService.placeOrder(userId, req));
    }

    @GetMapping("/{id}")
    public Mono<OrderResponse> getById(ServerWebExchange exchange,@PathVariable String id) {
        return AuthUtil.currentUser(exchange).flatMap(ctx ->
                orderService.getById(id, ctx.userId(), ctx.isAdmin()));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public Flux<OrderResponse> myOrders(ServerWebExchange exchange) {
        return AuthUtil.currentUserId(exchange)
                .flatMapMany(orderService::getMyOrders);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Mono<Void> cancel(ServerWebExchange exchange,@RequestBody OrderStatus order,@PathVariable String id) {
        return AuthUtil.currentUser(exchange).flatMap(ctx ->
                orderService.takeAction(id, ctx.userId(), ctx.isAdmin(),order));
    }
}
