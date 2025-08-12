package com.example.productservice.controller;

import com.example.productservice.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductStockController {

    private final StockService stockService;

    // Reserve stock (used by order-service)
    @PutMapping("/{id}/reserve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN') || hasAnyRole('USER')")
    public Mono<Void> reserve(@PathVariable String id, @RequestParam("qty") Integer req) {
        return stockService.reserve(id, req).then();
    }

    //  release stock
    @PutMapping("/{id}/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN')")
    public Mono<Void> release(@PathVariable String id, @RequestParam("qty") Integer req) {
        return stockService.release(id, req).then();
    }

}
