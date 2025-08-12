package com.example.orderservice.dto.proxy;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductResponse {

    private String id;
    private String productName;
    private Integer amountAvailable;
    private Integer cost;
    private String sellerId;
    private LocalDateTime createdAt;
}
