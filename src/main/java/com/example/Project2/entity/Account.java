package com.example.Project2.entity;

import com.example.Project2.enums.ROLES;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private ROLES role;
    @Column(nullable = false)
    private String numberAccount;
    @JsonIgnore
    @Column(nullable = false)
    private String passwordAccount;
    @Column(nullable = false)
    private String nameOwner;
    @Column(nullable = false)
    private LocalDate birthday;
    @Column(nullable = false)
    private String gender;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String numberPhone;
    @Column(nullable = false)
    private Instant createAt;
    private Instant deleteAt;
    @Column(nullable = false)
    private boolean blocked;
    @Column(nullable = false)
    private boolean authenticated;
    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "default_card_id")
    private Card defaultCard;
    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "account")
    private List<Card> listCard = new ArrayList<>();

    public void addCard(Card card) {
        this.listCard.add(card);
        card.setAccount(this);
    }

    public boolean checkAvailableAccount() {
        return deleteAt == null && !blocked && authenticated;
    }

    public void deleteCard(Card card) {
        this.listCard.remove(card);
        if (defaultCard != null && defaultCard.getId().equals(card.getId())) {
            defaultCard = this.listCard.stream()
                    .filter(c -> c.getDeleteAt() == null && !c.isBlocked())
                    .findFirst()
                    .orElse(null);
        }
        card.setDeleteAt(Instant.now());
    }
}
