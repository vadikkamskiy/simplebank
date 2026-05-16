package com.simplebank.demo.Repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.simplebank.demo.Entity.Card;
import com.simplebank.demo.Entity.CardStatus;

@Repository
public interface CardRepository extends JpaRepository<Card, Long> {
    List<Card> findByAccountId(Long id);
    Page<Card> findByAccount_UserId(Long userId, Pageable pageable);

    @Query("""
            select c from Card c
            where c.account.userId = :userId
              and (:status is null or c.cardStatus = :status)
              and (:search is null or c.last4 like concat('%', :search, '%'))
            """)
    Page<Card> findUserCards(
            @Param("userId") Long userId,
            @Param("status") CardStatus status,
            @Param("search") String search,
            Pageable pageable
    );

    @Query("""
            select c from Card c
            where (:status is null or c.cardStatus = :status)
              and (:search is null or c.last4 like concat('%', :search, '%'))
            """)
    Page<Card> findCards(
            @Param("status") CardStatus status,
            @Param("search") String search,
            Pageable pageable
    );
}
