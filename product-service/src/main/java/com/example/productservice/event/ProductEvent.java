package com.example.productservice.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data @Builder
@NoArgsConstructor @AllArgsConstructor
public class ProductEvent {
    private String id;
    private String productName;
    private Integer amountAvailable;
    private Integer cost;
    private String sellerId;
    private LocalDateTime time;
    private Events eventType;
}
