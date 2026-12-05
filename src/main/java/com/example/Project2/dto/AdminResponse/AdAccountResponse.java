package com.example.Project2.dto.AdminResponse;

import com.example.Project2.enums.ROLES;

import java.time.Instant;
import java.time.LocalDate;

public record AdAccountResponse(
        String id,
        ROLES role,
        String numberAccount,
        String nameOwner,
        LocalDate birthday,
        String gender,
        String email,
        String numberPhone,
        Instant createAt,
        Instant deleteAt,
        String defaultCard,
        boolean blocked,
        boolean authenticated
) {
}
