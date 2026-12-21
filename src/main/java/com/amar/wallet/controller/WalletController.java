package com.amar.wallet.controller;

import com.amar.wallet.dto.RegisterWalletRequest;
import com.amar.wallet.dto.WalletResponse;
import com.amar.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {
    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody RegisterWalletRequest request) {
        WalletResponse response = walletService.registerWallet(request); // send the incoming json data into the request mapping
        return ResponseEntity.status(HttpStatus.CREATED).body(response); // response got from the database
    }

    @GetMapping("{walletId}")
    public ResponseEntity<WalletResponse> getSpecificWallet(@PathVariable UUID walletId) {
        WalletResponse walletResponse = walletService.fetchSingleWallet(walletId);
        return ResponseEntity.ok(walletResponse);
    }

    @GetMapping("users/{userId}")
    public ResponseEntity<List<WalletResponse>> getWalletByUser(@PathVariable UUID userId) {
        List<WalletResponse> userWalletResponse = walletService.getWalletsByUserId(userId);
        return ResponseEntity.ok(userWalletResponse);
    }
}
