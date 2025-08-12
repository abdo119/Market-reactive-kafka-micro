package com.example.productservice.controller;

import com.example.productservice.dto.*;
import com.example.productservice.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {


    private final ProductService productService;
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")

    @GetMapping
    public Mono<PagedResponse<ProductResponse>>  getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "productName,asc") String sort
    ) {
        return productService.getAll(page,size,sort);
    }
    @PreAuthorize("hasRole('USER') || hasRole('ADMIN')")

    @GetMapping("/{id}")
    public Mono<ProductResponse> getById(@PathVariable String id) {
        return productService.getById(id);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Mono<ProductResponse> createProduct(ServerWebExchange exchange,
                                                               @Valid @RequestBody ProductRequest request) {
        String userId =  exchange.getAttribute("userId");

        return productService.create(request, userId );
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public Mono<Void> deleteProduct(@PathVariable String id,
                                                    ServerWebExchange exchange) {
        String userId =  exchange.getAttribute("userId");

        return productService.delete(id, userId);
    }

}
