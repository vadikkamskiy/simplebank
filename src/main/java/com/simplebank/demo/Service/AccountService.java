package com.simplebank.demo.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.simplebank.demo.DTO.response.AccountResponse;
import com.simplebank.demo.Entity.Account;
import com.simplebank.demo.Entity.AccountStatus;
import com.simplebank.demo.Repository.AccountRepository;
import com.simplebank.demo.Repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public AccountResponse getMyAccount(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        return accountRepository.findFirstByUserId(user.getId())
                .map(AccountResponse::from)
                .orElseThrow(() -> new NoSuchElementException("Account not found"));
    }

    @Transactional
    public AccountResponse createAccount(String email) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));

        accountRepository.findFirstByUserId(user.getId())
                .ifPresent(account -> {
                    throw new IllegalArgumentException("User already has an account");
                });

        Account account = new Account();
        account.setUserId(user.getId());
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency("USD");
        account.setAccountStatus(AccountStatus.PENDING);
        account.setCreatedAt(LocalDateTime.now());

        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional
    public void approveAccount(Long id) {
        var account = accountRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Account not found"));
        account.setAccountStatus(AccountStatus.ACTIVE);
    }
}
