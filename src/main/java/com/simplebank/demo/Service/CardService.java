package com.simplebank.demo.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.simplebank.demo.DTO.request.CreateCardRequest;
import com.simplebank.demo.DTO.response.CardResponse;
import com.simplebank.demo.Entity.Account;
import com.simplebank.demo.Entity.AccountStatus;
import com.simplebank.demo.Entity.Card;
import com.simplebank.demo.Entity.CardStatus;
import com.simplebank.demo.Entity.User;
import com.simplebank.demo.Repository.AccountRepository;
import com.simplebank.demo.Repository.CardRepository;
import com.simplebank.demo.Repository.UserRepository;
import com.simplebank.demo.Security.CardNumberEncryptor;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CardService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final UserRepository userRepository;
    private final CardNumberEncryptor cardNumberEncryptor;

    @Transactional
    public CardResponse createCard(CreateCardRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("User id is required");
        }
        if (request.getCardType() == null) {
            throw new IllegalArgumentException("Card type is required");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new NoSuchElementException("User not found"));
        Account account = accountRepository.findFirstByUserId(user.getId())
                .orElseGet(() -> createDefaultAccount(user));
        BigDecimal initialBalance = request.getInitialBalance() == null
                ? BigDecimal.ZERO
                : request.getInitialBalance();

        if (initialBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative");
        }

        String cardNumber = generateCardNumber();
        Card card = Card.builder()
                .account(account)
                .encryptedNumber(cardNumberEncryptor.encrypt(cardNumber))
                .last4(cardNumber.substring(cardNumber.length() - 4))
                .cardStatus(CardStatus.ACTIVE)
                .cardType(request.getCardType())
                .expiryDate(LocalDate.now().plusYears(4))
                .balance(initialBalance)
                .build();

        return CardResponse.from(cardRepository.save(card), user.getEmail());
    }

    @Transactional(readOnly = true)
    public List<CardResponse> getCardsByAccount(Long accountId) {
        return cardRepository.findByAccountId(accountId)
                .stream()
                .map(CardResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getUserCards(String email, CardStatus status, String search, Pageable pageable) {
        User user = getUser(email);
        return cardRepository.findUserCards(user.getId(), status, normalizeSearch(search), pageable)
                .map(CardResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<CardResponse> getAllCards(CardStatus status, String search, Pageable pageable) {
        return cardRepository.findCards(status, normalizeSearch(search), pageable)
                .map(card -> {
                    String ownerEmail = userRepository.findById(card.getAccount().getUserId())
                            .map(User::getEmail)
                            .orElse(null);
                    return CardResponse.from(card, ownerEmail);
                });
    }

    @Transactional(readOnly = true)
    public BigDecimal getCardBalance(Long cardId, String email) {
        Card card = getOwnedCard(cardId, email);
        return card.getBalance();
    }

    @Transactional
    public void blockCard(Long cardId) {
        Card card = getCard(cardId);
        card.setCardStatus(CardStatus.BLOCKED);
    }

    @Transactional
    public void activateCard(Long cardId) {
        Card card = getCard(cardId);
        if (card.getExpiryDate().isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Expired card cannot be activated");
        }
        card.setCardStatus(CardStatus.ACTIVE);
    }

    @Transactional
    public void deleteCard(Long cardId) {
        cardRepository.delete(getCard(cardId));
    }

    @Transactional
    public String requestCardBlock(Long cardId, String email) {
        Card card = getOwnedCard(cardId, email);
        if (card.getCardStatus() == CardStatus.BLOCK_REQUESTED) {
            return "Block already requested";
        }
        if (card.getCardStatus() == CardStatus.BLOCKED) {
            return "Card already blocked";
        }
        card.setCardStatus(CardStatus.BLOCK_REQUESTED);
        return "Block requested";
    }

    @Transactional
    public void transferBetweenOwnCards(String ownerEmail, Long fromCardId, Long toCardId, BigDecimal amount) {
        if (fromCardId == null || toCardId == null) {
            throw new IllegalArgumentException("Both card ids are required");
        }
        if (fromCardId.equals(toCardId)) {
            throw new IllegalArgumentException("Cannot transfer to the same card");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        Card from = getOwnedCard(fromCardId, ownerEmail);
        Card to = getOwnedCard(toCardId, ownerEmail);

        ensureActive(from);
        ensureActive(to);

        if (from.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Not enough money");
        }

        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
    }

    private Card getOwnedCard(Long cardId, String email) {
        User user = getUser(email);
        Card card = getCard(cardId);
        if (!card.getAccount().getUserId().equals(user.getId())) {
            throw new SecurityException("Card does not belong to current user");
        }
        return card;
    }

    private Card getCard(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new NoSuchElementException("Card not found"));
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("User not found"));
    }

    private Account createDefaultAccount(User user) {
        Account account = new Account();
        account.setUserId(user.getId());
        account.setBalance(BigDecimal.ZERO);
        account.setCurrency("USD");
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());
        return accountRepository.save(account);
    }

    private void ensureActive(Card card) {
        if (card.getCardStatus() != CardStatus.ACTIVE) {
            throw new IllegalArgumentException("Only active cards can be used for transfers");
        }
    }

    private String generateCardNumber() {
        StringBuilder number = new StringBuilder("400000");
        while (number.length() < 16) {
            number.append(RANDOM.nextInt(10));
        }
        return number.toString();
    }

    private String normalizeSearch(String search) {
        return search == null || search.isBlank() ? null : search.trim();
    }
}
