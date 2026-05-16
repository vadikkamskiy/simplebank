package com.simplebank.demo.Service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardService cardService;

    public void transfer(String ownerEmail, Long fromCardId, Long toCardId, BigDecimal amount) {
        cardService.transferBetweenOwnCards(ownerEmail, fromCardId, toCardId, amount);
    }
}
