package com.example.Project2.dto.UserResponse;

import com.example.Project2.enums.GRADECARD;
import com.example.Project2.enums.TYPECARD;

import java.time.Instant;

public record CreditCardResponse(
        TYPECARD typeCard,
        GRADECARD gradeCard,
        double balance,
        String numberCard,
        double maxLimitTrans,
        double minLimitTrans,
        Instant createAt,
        boolean blocked,
        int effectivenessTime,
        double feeTrans,
        double debt,
        double debtLimit,
        int term,
        double feeDebtForYear
) {
}
