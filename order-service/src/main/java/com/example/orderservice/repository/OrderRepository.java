package com.example.orderservice.repository;

import com.example.orderservice.model.Order;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;

public interface OrderRepository extends ReactiveMongoRepository<Order, String> {
    Flux<Order> findByBuyerIdOrderByCreatedAtDesc(String buyerId);

    Flux<Order> findByBuyerId(String buyerId);
}
