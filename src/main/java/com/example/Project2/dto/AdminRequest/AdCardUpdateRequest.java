package com.example.Project2.dto.AdminRequest;

import com.example.Project2.enums.GRADECARD;
import jakarta.validation.constraints.*;

public record AdCardUpdateRequest(
        @NotBlank
        @Pattern(regexp = "^[0-9]{12,19}$")
        String numberCard,

        @NotNull
        GRADECARD gradeCard,

        @Positive
        double maxLimitTrans,

        @PositiveOrZero
        double minLimitTrans,

        @NotNull
        Boolean blocked,

        @Positive
        int effectivenessTime,

        @PositiveOrZero
        double feeTrans
) {
}
