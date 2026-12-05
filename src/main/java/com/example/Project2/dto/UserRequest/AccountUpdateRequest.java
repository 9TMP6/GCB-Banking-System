package com.example.Project2.dto.UserRequest;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record AccountUpdateRequest(

        @NotBlank
        @Size(max = 100)
        String nameOwner,

        @NotNull
        @Past
        LocalDate birthday,

        @NotBlank
        @Size(min = 8, max = 100)
        String passwordAccount,

        @NotBlank
        @Pattern(regexp = "MALE|FEMALE|OTHER")
        String gender,

        @NotBlank
        @Email
        @Size(max = 100)
        String email,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10}$")
        String numberPhone
) {
}
