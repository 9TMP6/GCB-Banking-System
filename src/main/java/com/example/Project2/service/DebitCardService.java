package com.example.Project2.service;

import com.example.Project2.entity.HistoryTransaction;

public interface DebitCardService {
    HistoryTransaction sendMoney(double amount, String numberAccountTarget, String numberCard, String PIN, String content);

    HistoryTransaction deposit(double amount, String numberCard, String PIN, String content);

    HistoryTransaction withdraw(double amount, String numberCard, String PIN, String content);
}
