package com.amar.wallet.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public record DepositRequest(
        @NotNull
        @Digits(integer = 15, fraction = 4)
        @Positive
        BigDecimal amount,

        @NotBlank
        @Size(min = 3, max = 3)
        @Pattern(regexp = "^[A-Za-z]{3}$")
        String currency,

        @NotNull
        UUID walletId
) {}
