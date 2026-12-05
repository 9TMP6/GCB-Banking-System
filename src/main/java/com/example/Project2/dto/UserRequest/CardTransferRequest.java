package com.example.Project2.dto.UserRequest;

public record CardTransferRequest(
        double amount,
        String numberAccountTarget,
        String numberCard,
        String pin,
        String content
) {}