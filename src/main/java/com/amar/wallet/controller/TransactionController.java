package com.amar.wallet.controller;


import com.amar.wallet.dto.DepositRequest;
import com.amar.wallet.dto.TransactionResponse;
import com.amar.wallet.dto.TransferRequest;
import com.amar.wallet.security.CustomUserDetails;
import com.amar.wallet.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody DepositRequest request, @AuthenticationPrincipal CustomUserDetails currentUserDetails, @RequestHeader("Idempotency-Key") String idempotencyKey) {
        TransactionResponse response = transactionService.registerDeposit(idempotencyKey, request, currentUserDetails.getUserId());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/transfer")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request, @AuthenticationPrincipal CustomUserDetails currentUserDetails, @RequestHeader("Idempotency-Key") String idempotencyKey) {
        TransactionResponse transferResponse = transactionService.transfer(idempotencyKey, request, currentUserDetails.getUserId());
        return ResponseEntity.ok(transferResponse);
    }



}
