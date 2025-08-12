package com.example.orderservice.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor
public class CreateOrderRequest {
    @NotEmpty
    private List<Item> items;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class Item {
        @NotBlank private String productId;
        @Min(1)  private Integer quantity;
    }
}