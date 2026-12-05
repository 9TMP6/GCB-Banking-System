package com.example.Project2.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class HistoryTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false)
    private String source;
    @Column(nullable = false)
    private String target;
    @Column(nullable = false)
    private double amount;
    @Column(nullable = false)
    private Instant time;
    @Column(nullable = false)
    private String content;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ManyToOne
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    public static HistoryTransaction create(
            Card card,
            Account account,
            String source,
            String target,
            double amount,
            String content
    ) {
        HistoryTransaction history = new HistoryTransaction();
        history.setCard(card);
        history.setAccount(account);
        history.setSource(source);
        history.setTarget(target);
        history.setAmount(amount);
        history.setTime(Instant.now());
        history.setContent(
                (content == null || content.isBlank()) ? "Giao dịch thẻ" : content.trim()
        );
        return history;
    }
}
