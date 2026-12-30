package com.amar.wallet.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record RegisterWalletRequest(
        @NotBlank
        @Pattern(regexp = "^[A-Za-z]{3}$")
        @Size(min = 3, max = 3)
        String currency
) {
}

