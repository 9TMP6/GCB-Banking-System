package com.example.Project2.dto.UserResponse;

import java.time.Instant;

public record HistoryTransactionResponse(
        String id,
        String source,
        String target,
        double amount,
        Instant time,
        String content,
        String numberCard
) {
}
