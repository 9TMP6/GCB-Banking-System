package com.example.Project2.repository;

import com.example.Project2.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, String> {
    List<Card> findAllByDeleteAtIsNullAndAccountNumberAccount(String numberAccount);

    Optional<Card> findByNumberCardAndDeleteAtIsNull(String numberCard);

    List<Card> findAllByNumberCard(String numberCard);

    boolean existsByNumberCardAndDeleteAtIsNull(String numberCard);

}
