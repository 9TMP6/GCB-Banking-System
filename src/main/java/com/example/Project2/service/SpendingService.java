package com.example.Project2.service;

import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.Spending;

import java.time.Instant;
import java.util.List;

public interface SpendingService {
    SpendingResponse createSpending(Spending entity);

    boolean deleteSpending(String id);

    List<SpendingResponse> showSpending(String numberCard);

    List<SpendingResponse> showSpendingAd(String numberCard);

    List<SpendingResponse> findSpending(Instant dateSpending, String numberCard);

    List<SpendingResponse> findSpendingAd(Instant dateSpending, String numberAccount);
}