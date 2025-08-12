// ProductFilter.java
package com.example.productservice.dto;

import lombok.Builder;
import lombok.Data;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;

@Data @Builder
public class ProductFilter {
    private String sellerId;          // exact
    private Integer minPrice;         // cost >=
    private Integer maxPrice;         // cost <=
    private Boolean inStockOnly;      // amountAvailable > 0
    private LocalDateTime createdFrom;
    private LocalDateTime createdTo;
    private String sortBy;            // id|name|cost|stock|created
    private String sortDir;           // asc|desc
    @Builder.Default private int page = 0;
    @Builder.Default private int size = 20;

    public PageRequest pageRequest() {
        return PageRequest.of(page, size);
    }
}
