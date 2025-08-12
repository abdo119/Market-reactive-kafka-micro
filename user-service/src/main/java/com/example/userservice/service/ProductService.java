package com.example.userservice.service;

import com.example.userservice.dto.proxy.*;
import com.example.userservice.proxy.ProductClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Slf4j
@Service
public class ProductService {

    ProductClient productClient;

    public ProductService(ProductClient productClient) {
        this.productClient = productClient;
    }

    public Mono<ProductResponse> createProduct(ProductRequest request) {
        log.info("➡️ Calling createProduct with request: {}", request);
        return productClient.createProduct(request)
                .doOnSuccess(response -> log.info("✅ Product created: {}", response))
                .doOnError(error -> log.error("❌ Error creating product", error));
    }

    public Mono<PagedResponse<ProductResponse>> getAllProducts(int page, int size, String sort) {
        log.info("➡️ Fetching all products");

        return productClient.getAll(page, size, sort)
              //  .contextWrite(ctx -> ctx.put("Authorization", token))
               .doOnSuccess(success -> {
                   log.info("✅ Fetched all products");
               })
                .doOnError(error -> log.error("❌ Error fetching products", error));
    }

    public Mono<ProductResponse> getProductById(String id) {
        log.info("➡️ Fetching product by ID: {}", id);
        return productClient.getById(id)
                .doOnSuccess(product -> log.info("✅ Fetched product: {}", product))
                .doOnError(error -> log.error("❌ Error fetching product by ID", error));
    }

    public Mono<Void> deleteProduct(String id) {
        log.info("➡️ Deleting product by ID: {}", id);
        return productClient.deleteProduct(id)
                .doOnSuccess(result -> log.info("✅ Deleted product with ID: {}", id))
                .doOnError(error -> log.error("❌ Error deleting product", error));
    }

    public Mono<PagedResponse<ProductResponse>> search(
            String sellerId,
            Integer minPrice,
            Integer maxPrice,
            Boolean inStockOnly,
            String sortBy,
            String sortDir,
            int page,
            int size
            ){
        return productClient.search(sellerId, minPrice, maxPrice, inStockOnly, sortBy, sortDir, page, size);

    }
    public Flux<PriceBucket> priceBuckets(){
        return productClient.priceBuckets();
    }
    public Flux<TopSeller> topSellers(int limit){
        return productClient.topSellers(limit);
    }
    public Flux<DailyCreated> createdPerDay( int days){
        return productClient.createdPerDay(days);
    }

}
