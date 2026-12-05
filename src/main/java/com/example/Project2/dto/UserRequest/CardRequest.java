package com.example.Project2.dto.UserRequest;

import com.example.Project2.enums.TYPECARD;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CardRequest(
        @Size(min = 8, max = 100)
        String passwordAccount,

        @NotNull
        TYPECARD typeCard,

        @NotBlank
        @Pattern(regexp = "^[0-9]{6}$")
        String PIN,

        @NotBlank
        @Pattern(regexp = "^[0-9]{12,19}$")
        String numberCard
) {
}
