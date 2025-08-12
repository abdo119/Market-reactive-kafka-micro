package com.example.notificationservice.dto;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class OrderPlacedEvent {
    private String orderId;
    private String buyerId;
    private Integer total;
    private int cost;
    private LocalDateTime time;
    private List<Line> items;
    private String eventType;

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Line {
        private String productId;
        private String productName;
        private Integer quantity;
        private Integer unitPrice;
        private Integer lineTotal;
    }
}
