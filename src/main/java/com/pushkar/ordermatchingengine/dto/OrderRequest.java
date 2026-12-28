package com.pushkar.ordermatchingengine.dto;

import java.math.BigDecimal;

import com.pushkar.ordermatchingengine.model.OrderSide;
import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;

@Getter 
@Setter 
public class OrderRequest {

    @Schema(example = "test-user")
    @NotBlank(message = "ownerId is required")
    private String ownerId;

    @Schema(example = "TATA")
    @NotBlank(message = "symbol is required")
    private String symbol;

    @Schema(example = "BUY")
    @NotNull(message = "side is required")
    private OrderSide side;

    @Schema(example = "101.50")
    @NotNull @Positive(message = "price must be positive")
    private BigDecimal price;

    @Schema(example = "10")
    @NotNull @Positive(message = "quantity must be positive")
    private BigDecimal quantity;
}
