package com.example.orderservice.dto;

import lombok.*;
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderItem {
    private String productId;
    private String productName;
    private Integer quantity;
    private Integer unitPrice;   // in cents
    private Integer lineTotal;   // quantity * unitPrice
}
