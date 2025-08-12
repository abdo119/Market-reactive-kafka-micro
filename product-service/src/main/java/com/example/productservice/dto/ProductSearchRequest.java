// dto/ProductSearchRequest.java
package com.example.productservice.dto;

import jakarta.validation.constraints.Min;
import lombok.Data;

@Data
public class ProductSearchRequest {
    private String text;          // regex over productName
    private String sellerId;      // filter by seller
    private Integer minCost;
    private Integer maxCost;
    private Boolean inStockOnly;  // amountAvailable > 0

    private String sortBy;        // productName | cost | amountAvailable
    private String sortDir;       // asc | desc

    @Min(0)
    private Integer page = 0;

    @Min(1)
    private Integer size = 20;
}
