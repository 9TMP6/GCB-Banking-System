package com.example.Project2.dto.UserResponse;

import java.time.Instant;

public record SpendingResponse(
        String id,
        Instant dateSpending,
        double amount,
        Instant deleteAt
) {
}
