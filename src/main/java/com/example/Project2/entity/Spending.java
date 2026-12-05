package com.example.Project2.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class Spending {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false, unique = true)
    private Instant dateSpending;
    @Column(nullable = false)
    private double amount;
    private Instant deleteAt;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne
    @JoinColumn(name = "credit_id")
    private CreditCard creditCard;

    public static Spending create(
            CreditCard creditCard,
            double amount,
            Instant dateSpending
    ) {
        Spending spending = new Spending();
        spending.setCreditCard(creditCard);
        spending.setAmount(amount);
        spending.setDateSpending(dateSpending != null ? dateSpending : Instant.now());
        spending.setDeleteAt(null);
        return spending;
    }

    public double plusSpending(double amount) {
        return this.amount += amount;
    }

    public double minusSpending(double amount) {
        return this.amount -= amount;
    }

    public void deleteSpending() {
        this.deleteAt = Instant.now();
    }
}
