package com.example.Project2.dto.UserResponse;

import java.time.Instant;
import java.time.LocalDate;

public record AccountResponse(
        String numberAccount,
        String nameOwner,
        LocalDate birthday,
        String gender,
        String email,
        String numberPhone,
        Instant createAt,
        String defaultCard,
        boolean blocked,
        boolean authenticated
) {
}
