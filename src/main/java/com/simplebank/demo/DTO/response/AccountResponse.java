package com.simplebank.demo.DTO.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.simplebank.demo.Entity.Account;
import com.simplebank.demo.Entity.AccountStatus;

public record AccountResponse(
        Long id,
        Long userId,
        BigDecimal balance,
        String currency,
        AccountStatus status,
        LocalDateTime createdAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getUserId(),
                account.getBalance(),
                account.getCurrency(),
                account.getAccountStatus(),
                account.getCreatedAt()
        );
    }
}
