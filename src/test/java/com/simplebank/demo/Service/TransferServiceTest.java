package com.simplebank.demo.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import com.simplebank.demo.DTO.request.CreateCardRequest;
import com.simplebank.demo.DTO.response.CardResponse;
import com.simplebank.demo.Entity.CardStatus;
import com.simplebank.demo.Entity.CardType;
import com.simplebank.demo.Entity.Role;
import com.simplebank.demo.Entity.User;
import com.simplebank.demo.Repository.CardRepository;
import com.simplebank.demo.Repository.UserRepository;

@SpringBootTest
@Transactional
class TransferServiceTest {

    @Autowired
    private TransferService transferService;

    @Autowired
    private CardService cardService;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    void shouldTransferMoneyBetweenOwnCards() {
        User user = saveUser("owner@test.com");
        CardResponse from = createCard(user.getId(), "100.00");
        CardResponse to = createCard(user.getId(), "0.00");

        transferService.transfer(user.getEmail(), from.id(), to.id(), new BigDecimal("50.00"));

        assertEquals(new BigDecimal("50.00"), cardRepository.findById(from.id()).orElseThrow().getBalance());
        assertEquals(new BigDecimal("50.00"), cardRepository.findById(to.id()).orElseThrow().getBalance());
    }

    @Test
    void shouldRejectNegativeTransferAmount() {
        User user = saveUser("negative@test.com");
        CardResponse from = createCard(user.getId(), "100.00");
        CardResponse to = createCard(user.getId(), "0.00");

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(user.getEmail(), from.id(), to.id(), new BigDecimal("-10.00")));
    }

    @Test
    void shouldRejectTransferToAnotherUsersCard() {
        User owner = saveUser("first@test.com");
        User stranger = saveUser("second@test.com");
        CardResponse from = createCard(owner.getId(), "100.00");
        CardResponse to = createCard(stranger.getId(), "0.00");

        assertThrows(SecurityException.class,
                () -> transferService.transfer(owner.getEmail(), from.id(), to.id(), new BigDecimal("10.00")));
    }

    @Test
    void shouldRejectTransferFromBlockedCard() {
        User user = saveUser("blocked-card@test.com");
        CardResponse from = createCard(user.getId(), "100.00");
        CardResponse to = createCard(user.getId(), "0.00");
        var blockedCard = cardRepository.findById(from.id()).orElseThrow();
        blockedCard.setCardStatus(CardStatus.BLOCKED);

        assertThrows(IllegalArgumentException.class,
                () -> transferService.transfer(user.getEmail(), from.id(), to.id(), new BigDecimal("10.00")));
    }

    private User saveUser(String email) {
        User user = new User();
        user.setEmail(email);
        user.setPassword("pass");
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    private CardResponse createCard(Long userId, String balance) {
        CreateCardRequest request = new CreateCardRequest();
        request.setUserId(userId);
        request.setCardType(CardType.DEBIT);
        request.setInitialBalance(new BigDecimal(balance));
        return cardService.createCard(request);
    }
}
