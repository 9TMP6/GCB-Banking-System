package com.example.Project2.service;

import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.HistoryTransaction;

import java.time.Instant;
import java.util.List;

public interface CreditCardService {
    HistoryTransaction sendMoney(double amount, String numberAccountTarget, String numberCard, String PIN, String content);

    HistoryTransaction deposit(double amount, String numberCard, String PIN, String content);

    HistoryTransaction withdraw(double amount, String numberCard, String PIN, String content);

    List<SpendingResponse> showSpending(String numberCard);

    List<SpendingResponse> findSpending(Instant dateSpending, String numberCard);

    double sumDebt(String numberCard);
}