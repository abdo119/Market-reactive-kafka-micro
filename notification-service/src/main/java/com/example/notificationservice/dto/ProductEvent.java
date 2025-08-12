package com.example.notificationservice.dto;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class ProductEvent {
    public enum Type { CREATED, UPDATED, DELETED }
    private Type type;
    private String id;
    private int amountAvailable;
    private String productName;
    private Integer cost;
    private String sellerId;
}
