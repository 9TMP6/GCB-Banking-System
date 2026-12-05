package com.example.Project2.dto.UserRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreditCardRequest(
        @NotBlank
        @Pattern(regexp = "^[0-9]{6}$")
        String PIN,

        @NotBlank
        @Pattern(regexp = "^[0-9]{12,19}$")
        String numberCard
) {
}
