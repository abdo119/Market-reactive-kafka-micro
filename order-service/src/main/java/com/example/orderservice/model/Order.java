package com.example.orderservice.model;

import com.example.orderservice.dto.OrderItem;
import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document("orders")
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id
    private String id;
    private String buyerId;
    private List<OrderItem> items;
    private Integer total;
    private OrderStatus status;// sum of lineTotal
    private LocalDateTime createdAt;
}
