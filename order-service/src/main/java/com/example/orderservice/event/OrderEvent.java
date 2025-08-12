package com.example.orderservice.event;

import com.example.orderservice.dto.CreateOrderRequest;
import com.example.orderservice.dto.Item;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data @Builder
@NoArgsConstructor @AllArgsConstructor
public class OrderEvent {
    private String orderId;
    private String buyerId;
    private List<Item> items;
    private Integer total;
    private Integer cost;
    private LocalDateTime time;
    private Events eventType;
}
