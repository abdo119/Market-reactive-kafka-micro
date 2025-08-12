package com.example.userservice.proxy;

import com.example.userservice.config.ProductFeignConfig;
import com.example.userservice.dto.proxy.*;
import org.springframework.web.bind.annotation.*;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
@ReactiveFeignClient(
        name = "product-service",
        url = "http://localhost:8082",
        configuration = ProductFeignConfig.class
)
public interface ProductClient {

    @PostMapping("/api/products")
    Mono<ProductResponse> createProduct(@RequestBody ProductRequest request);

    @GetMapping("/api/products")
    Mono<PagedResponse<ProductResponse>> getAll(    @RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "20") int size,
                                                    @RequestParam(defaultValue = "productName,asc") String sort);

    @GetMapping("/api/products/{id}")
    Mono<ProductResponse> getById(@PathVariable String id);

    @DeleteMapping("/api/products/{id}")
    Mono<Void> deleteProduct(@PathVariable String id);


    // Aggregations


    @GetMapping("/api/products/agg/search")
     Mono<PagedResponse<ProductResponse>> search(

            @RequestParam(required = false) String sellerId,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false, defaultValue = "false") Boolean inStockOnly,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    );
    @GetMapping("/api/products/agg/price-buckets")
     Flux<PriceBucket> priceBuckets();

    @GetMapping("/api/products/agg/top-sellers")
     Flux<TopSeller> topSellers(@RequestParam(defaultValue = "5") int limit);
    @GetMapping("/api/products/agg/created-per-day")
     Flux<DailyCreated> createdPerDay(@RequestParam(defaultValue = "7") int days);
}
