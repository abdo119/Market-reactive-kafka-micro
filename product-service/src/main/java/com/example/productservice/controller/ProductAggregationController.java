package com.example.productservice.controller;

import com.example.productservice.dto.*;
import com.example.productservice.service.ProductAggregationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;


@RestController
@RequestMapping("/api/products/agg")
@RequiredArgsConstructor
public class ProductAggregationController {

    private final ProductAggregationService service;
   // @PreAuthorize("hasRole('USER')")
    @GetMapping("/search")
    public Mono<PagedResponse<ProductResponse>> search(

            @RequestParam(required = false) String sellerId,
            @RequestParam(required = false) Integer minPrice,
            @RequestParam(required = false) Integer maxPrice,
            @RequestParam(required = false, defaultValue = "false") Boolean inStockOnly,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        ProductFilter f = ProductFilter.builder()
                .sellerId(sellerId)
                .minPrice(minPrice)
                .maxPrice(maxPrice)
                .inStockOnly(inStockOnly)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .page(Math.max(page, 0))
                .size(Math.min(Math.max(size, 1), 100))
                .build();
        return service.page(f);
    }
  //  @PreAuthorize("hasRole('USER')")

    @GetMapping("/price-buckets")
    public Flux<PriceBucket> priceBuckets() {
        return service.priceHistogram();
    }
  //  @PreAuthorize("hasRole('USER')")

    @GetMapping("/top-sellers")
    public Flux<TopSeller> topSellers(@RequestParam(defaultValue = "5") int limit) {
        return service.topSellers(limit);
    }
 //   @PreAuthorize("hasRole('USER')")

    @GetMapping("/created-per-day")
    public Flux<DailyCreated> createdPerDay(@RequestParam(defaultValue = "7") int days) {
        return service.createdPerDay(days);
    }
}
