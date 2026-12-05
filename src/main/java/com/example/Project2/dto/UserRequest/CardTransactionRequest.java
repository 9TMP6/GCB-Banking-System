package com.example.Project2.dto.UserRequest;

public record CardTransactionRequest(
        double amount,
        String numberCard,
        String pin,
        String content
) {}