package com.example.orderservice.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
    public  class Item {
        private String productId;
        private Integer quantity;
        private Integer unitPrice;
        private Integer lineTotal;
    }