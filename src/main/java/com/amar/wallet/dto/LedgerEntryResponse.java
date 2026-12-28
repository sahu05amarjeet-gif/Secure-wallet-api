package com.amar.wallet.dto;

import com.amar.wallet.enums.EntryType;
import com.amar.wallet.enums.TransactionType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record LedgerEntryResponse(

        UUID id,

        BigDecimal amount,

        EntryType entryType,

        UUID walletId,

        UUID transactionId,

        TransactionType transactionType,

        String currency,

        Instant createdAt


        ) {

}
