package com.example.orderservice.dto;

import lombok.Data;

@Data
public class ProductDto {
    private String id;
    private String productName;
    private Integer amountAvailable;
    private Integer cost;
    private String sellerId;
}
