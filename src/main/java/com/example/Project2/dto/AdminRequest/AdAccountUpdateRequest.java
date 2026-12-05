package com.example.Project2.dto.AdminRequest;

import com.example.Project2.enums.ROLES;
import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record AdAccountUpdateRequest(
        @NotBlank
        @Size(max = 100)
        String nameOwner,

        @NotNull
        @Past
        LocalDate birthday,

        @NotBlank
        @Pattern(regexp = "MALE|FEMALE|OTHER")
        String gender,

        @NotBlank
        @Email
        @Size(max = 100)
        String email,

        @NotBlank
        @Pattern(regexp = "^[0-9]{10}$")
        String numberPhone,

        @NotNull
        ROLES role,

        @NotNull
        Boolean blocked,

        @NotNull
        Boolean authenticated
) {
}
