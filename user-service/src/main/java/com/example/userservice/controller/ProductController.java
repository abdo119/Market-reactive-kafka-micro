package com.example.userservice.controller;

import com.example.userservice.dto.proxy.*;
import com.example.userservice.service.ProductService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/product")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping()
    Mono<ProductResponse> createProduct(@RequestBody ProductRequest request){
        return productService.createProduct(request);
    }

    @GetMapping
    Mono<PagedResponse<ProductResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "productName,asc") String sort
    ){
        return productService.getAllProducts(page, size, sort);
    }
    @GetMapping("/{id}")
    Mono<ProductResponse> getById(@PathVariable String id){
        return productService.getProductById(id);
    }
    @DeleteMapping("/{id}")
    Mono<Void> deleteProduct(@PathVariable String id){
        return productService.deleteProduct(id);
    }
    @GetMapping("/agg/search")
    public Mono<PagedResponse<ProductResponse>> search(

            @RequestParam(required = false) String sellerId,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false, defaultValue = "false") Boolean inStockOnly,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ){
        return productService.search(sellerId, minPrice, maxPrice, inStockOnly, sortBy, sortDir, page, size);
    }
    @GetMapping("/agg/price-buckets")
    public Flux<PriceBucket> priceBuckets(){
        return productService.priceBuckets();
    }
    @GetMapping("/agg/top-sellers")
    public Flux<TopSeller> topSellers(@RequestParam(defaultValue = "5") int limit){
        return productService.topSellers(limit);
    }
    @GetMapping("/agg/created-per-day")
    public Flux<DailyCreated> createdPerDay(@RequestParam(defaultValue = "7") int days){
        return productService.createdPerDay(days);
    }
}
