package com.simplebank.demo.DTO.request;

import java.math.BigDecimal;

import com.simplebank.demo.Entity.CardType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class CreateCardRequest {
    @NotNull(message = "User id is required")
    private Long userId;

    @NotNull(message = "Card type is required")
    private CardType cardType;

    @PositiveOrZero(message = "Initial balance cannot be negative")
    private BigDecimal initialBalance;
}
