package com.simplebank.demo.DTO.response;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.simplebank.demo.Entity.Card;
import com.simplebank.demo.Entity.CardStatus;
import com.simplebank.demo.Entity.CardType;

public record CardResponse(
        Long id,
        String maskedNumber,
        Long ownerId,
        String ownerEmail,
        LocalDate expiryDate,
        CardStatus status,
        CardType type,
        BigDecimal balance
) {
    public static CardResponse from(Card card) {
        return new CardResponse(
                card.getId(),
                card.getMaskedNumber(),
                card.getAccount().getUserId(),
                null,
                card.getExpiryDate(),
                card.getCardStatus(),
                card.getCardType(),
                card.getBalance()
        );
    }

    public static CardResponse from(Card card, String ownerEmail) {
        return new CardResponse(
                card.getId(),
                card.getMaskedNumber(),
                card.getAccount().getUserId(),
                ownerEmail,
                card.getExpiryDate(),
                card.getCardStatus(),
                card.getCardType(),
                card.getBalance()
        );
    }
}
