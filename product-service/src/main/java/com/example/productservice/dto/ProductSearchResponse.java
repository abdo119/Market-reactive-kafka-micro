// dto/ProductSearchResponse.java
package com.example.productservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class ProductSearchResponse {
    private List<ProductResponse> items;
    private long total;
    private List<SellerCount> bySeller;
    private List<PriceBucket> priceBuckets;

    @Data @AllArgsConstructor
    public static class SellerCount {
        private String sellerId;
        private long count;
    }

    @Data @AllArgsConstructor
    public static class PriceBucket {
        private String bucket; // "0-499", "500-999", "1000-1999", "2000+"
        private long count;
    }
}
