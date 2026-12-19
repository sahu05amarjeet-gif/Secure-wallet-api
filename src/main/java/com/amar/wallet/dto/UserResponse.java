package com.amar.wallet.dto;

import com.amar.wallet.enums.AccountStatus;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

// The information we want to send to the client, never a password.
public record UserResponse(
        UUID userId,

        String userName,

        LocalDate dob,

        String userPhoneNumber,

        String userEmail,

        AccountStatus accountStatus,

        Instant createdAt
) {
}
