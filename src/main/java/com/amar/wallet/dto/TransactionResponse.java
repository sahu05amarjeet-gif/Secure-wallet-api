package com.amar.wallet.dto;

import com.amar.wallet.enums.TransactionStatus;
import com.amar.wallet.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * @param id
 * @param type
 * @param status
 * @param time
 * @param amount
 * @param currency
 */
public record TransactionResponse(
    UUID id,

    TransactionType type,

    TransactionStatus status,

    Instant time,

    BigDecimal amount,

    String currency,

    String idempotencyKey

) {
}
