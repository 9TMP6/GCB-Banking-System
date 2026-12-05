package com.example.Project2.repository;

import com.example.Project2.entity.Spending;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface SpendingRepository extends JpaRepository<Spending, String> {
    Optional<Spending> findByIdAndDeleteAtIsNull(String id);

    List<Spending> findAllByCreditCardNumberCardAndDeleteAtIsNull(String numberCard);

    List<Spending> findAllByCreditCardNumberCard(String numberCard);

    List<Spending> findAllByDateSpendingAndCreditCardNumberCardAndDeleteAtIsNull(Instant dateSpending, String numberCard);

    List<Spending> findAllByDateSpendingAndCreditCardAccountNumberAccountAndDeleteAtIsNull(Instant dateSpending, String numberAccount);
}