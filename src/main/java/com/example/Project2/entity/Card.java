package com.example.Project2.entity;

import com.example.Project2.enums.GRADECARD;
import com.example.Project2.enums.TYPECARD;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Entity
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY, property = "typeCard", visible = true, defaultImpl = DebitCard.class)
@JsonSubTypes({
        @JsonSubTypes.Type(value = DebitCard.class, name = "DEBIT"),
        @JsonSubTypes.Type(value = CreditCard.class, name = "CREDIT")
})
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Enumerated(value = EnumType.STRING)
    private TYPECARD typeCard;
    @Enumerated(value = EnumType.STRING)
    private GRADECARD gradeCard;
    @Column(nullable = false)
    private double balance;
    @JsonIgnore
    @Column(nullable = false)
    private String PIN;
    @Column(nullable = false)
    private String numberCard;
    @Column(nullable = false)
    private double maxLimitTrans;
    @Column(nullable = false)
    private double minLimitTrans;
    @Column(nullable = false)
    private Instant createAt;
    private Instant deleteAt;
    @Column(nullable = false)
    private boolean blocked;
    @Column(nullable = false)
    private int effectivenessTime;
    @Column(nullable = false)
    private double feeTrans;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "account_id")
    private Account account;

    private boolean overTime() {
        if (createAt == null || effectivenessTime <= 0)
            return true;
        Instant expired = createAt.plus(Duration.ofDays(365L * effectivenessTime));
        return Instant.now().isAfter(expired);
    }

    public boolean availabeCard() {
        return deleteAt == null && !blocked && !overTime();
    }

    public double deposit(double amount) {
        this.balance += amount;
        return amount;
    }

    public double withdraw(double amount){
        this.balance-=amount;
        return amount;
    }
}
