package com.amar.wallet.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;


//This is the information we get as a request from the client and then we process it in service layer before sending response.
public record RegisterUserRequest(
        @NotBlank
        @Size(min = 3, max = 30)
        String userName,

        @NotNull
        @Past
        LocalDate dob,

        @Size(max = 20)
        String userPhoneNumber,

        @NotBlank
        @Size(max = 255)
        @Email // checks the email format
        String userEmail,

        @NotBlank
        @Size(min = 8, max = 72)
        String password) {
    // record automatically creates the constructor we dont have to manually create them.
}
