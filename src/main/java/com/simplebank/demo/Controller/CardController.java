package com.simplebank.demo.Controller;

import java.math.BigDecimal;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.simplebank.demo.DTO.request.CreateCardRequest;
import com.simplebank.demo.DTO.request.TransferRequest;
import com.simplebank.demo.DTO.response.CardResponse;
import com.simplebank.demo.Entity.CardStatus;
import com.simplebank.demo.Service.CardService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/cards")
@RequiredArgsConstructor
public class CardController {

    private final CardService cardService;

    @PostMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public CardResponse createCard(@Valid @RequestBody CreateCardRequest request) {
        return cardService.createCard(request);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public Page<CardResponse> getAllCards(
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        return cardService.getAllCards(status, search, pageable);
    }

    @PostMapping("/admin/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    public void blockCard(@PathVariable Long id) {
        cardService.blockCard(id);
    }

    @PostMapping("/admin/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    public void activateCard(@PathVariable Long id) {
        cardService.activateCard(id);
    }

    @DeleteMapping("/admin/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCard(@PathVariable Long id) {
        cardService.deleteCard(id);
    }

    @GetMapping("/my")
    public Page<CardResponse> getMyCards(
            Authentication authentication,
            @RequestParam(required = false) CardStatus status,
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        return cardService.getUserCards(authentication.getName(), status, search, pageable);
    }

    @PostMapping("/my/{id}/block-request")
    public String blockRequest(@PathVariable Long id, Authentication authentication) {
        return cardService.requestCardBlock(id, authentication.getName());
    }

    @GetMapping("/my/{id}/balance")
    public BigDecimal getBalance(@PathVariable Long id, Authentication authentication) {
        return cardService.getCardBalance(id, authentication.getName());
    }

    @PostMapping("/my/transfer")
    public void transfer(@Valid @RequestBody TransferRequest request, Authentication authentication) {
        cardService.transferBetweenOwnCards(
                authentication.getName(),
                request.getFromCardId(),
                request.getToCardId(),
                request.getAmount()
        );
    }
}
