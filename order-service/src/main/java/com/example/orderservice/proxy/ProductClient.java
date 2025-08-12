package com.example.orderservice.proxy;

import com.example.orderservice.config.ProductFeignConfig;
import com.example.orderservice.dto.proxy.ProductResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;
@ReactiveFeignClient(
        name = "product-service",
        url = "http://localhost:8082",
        configuration = ProductFeignConfig.class
)
public interface ProductClient {
    @GetMapping("/api/products/{id}")
    Mono<ProductResponse> getById(@PathVariable String id);

    // reserve stock (you already can expose this in product-service)
    @PutMapping("/api/products/{id}/reserve")
    Mono<Void> reserve(@PathVariable String id, @RequestParam("qty") int qty);

    @PutMapping("/api/products/{id}/release")
    Mono<Void> release(@PathVariable String id, @RequestParam("qty") int qty);
}
