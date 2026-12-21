package com.amar.wallet.dto;

import com.amar.wallet.entity.User;
import com.amar.wallet.enums.WalletStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record WalletResponse(
        UUID walletId,

        UUID userId,

        BigDecimal balance,

        String currency,

        Instant createdAt,

        Instant updatedAt,

        WalletStatus walletStatus
) {
}
