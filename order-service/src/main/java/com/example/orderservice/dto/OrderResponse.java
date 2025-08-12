package com.example.orderservice.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private String id;
    private String buyerId;
    private List<OrderItem> items;
    private Integer total;
    private String status;
    private LocalDateTime createdAt;

}