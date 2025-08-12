package com.example.userservice.dto.proxy;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequest {

    @NotBlank(message = "{product.name.required}")
    private String productName;

    @NotNull(message = "{product.amountAvailable.required}")
    @Min(value = 0, message = "{product.amountAvailable.min}")
    private Integer amountAvailable;

    @NotNull(message = "{product.cost.required}")
    @Min(value = 0, message = "{product.cost.min}")
    private Integer cost;
}
