package com.example.Project2.dto.AdminResponse;

import com.example.Project2.enums.GRADECARD;
import com.example.Project2.enums.TYPECARD;

import java.time.Instant;

public record AdCardResponse(
        String id,
        TYPECARD typeCard,
        GRADECARD gradeCard,
        double balance,
        String numberCard,
        double maxLimitTrans,
        double minLimitTrans,
        Instant createAt,
        Instant deleteAt,
        boolean blocked,
        int effectivenessTime,
        double feeTrans,
        String nameOwner
) {
}
