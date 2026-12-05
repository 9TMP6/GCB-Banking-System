package com.example.Project2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import lombok.experimental.SuperBuilder;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Getter
@Setter
@PrimaryKeyJoinColumn(name = "card_id")
public class CreditCard extends Card {
    @Column(nullable = false)
    private double debt;
    @Column(nullable = false)
    private double debtLimit;
    @Column(nullable = false)
    private int term;
    @Column(nullable = false)
    private double feeDebtForYear;

    @Builder.Default
    @OneToMany(mappedBy = "creditCard")
    private List<Spending> spending = new ArrayList<>();
    public void addDebt(double amount) {
        this.debt += amount;
    }

    public void payDebt(double amount) {
        this.debt = Math.max(0, this.debt - amount);
    }
}
