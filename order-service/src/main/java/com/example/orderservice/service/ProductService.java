package com.example.orderservice.service;

import com.example.orderservice.dto.proxy.ProductResponse;
import com.example.orderservice.proxy.ProductClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ProductService {

    ProductClient productClient;

    public ProductService(ProductClient productClient) {
        this.productClient = productClient;
    }


    public Mono<ProductResponse> getProductById(String id) {
        log.info("➡️ Fetching product by ID: {}", id);
        return productClient.getById(id)
                .doOnSuccess(product -> log.info("✅ Fetched product: {}", product))
                .doOnError(error -> log.error("❌ Error fetching product by ID", error));
    }

    Mono<Void> reserve(String id,int qty){
        return productClient.reserve(id,qty)
                .doOnSuccess(product -> log.info("✅ reserved product: {}", product))
                .doOnError(error -> log.error("❌ Error reserved product by ID", error));

    }
    Mono<Void> release(String id,int qty){
        return productClient.release(id,qty)
                .doOnSuccess(product -> log.info("✅ release product: {}", product))
                .doOnError(error -> log.error("❌ Error release product by ID", error));

    }




}
