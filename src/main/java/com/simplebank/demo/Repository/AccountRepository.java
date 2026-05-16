package com.simplebank.demo.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.simplebank.demo.Entity.Account;
import com.simplebank.demo.Entity.AccountStatus;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<List<Account>> findByAccountStatus(AccountStatus status);
    Optional<List<Account>> findByUserId(Long userId);
    Optional<Account> findFirstByUserId(Long userId);
}
