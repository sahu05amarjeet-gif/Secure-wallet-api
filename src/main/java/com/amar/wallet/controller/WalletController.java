package com.amar.wallet.controller;

import com.amar.wallet.dto.LedgerEntryResponse;
import com.amar.wallet.dto.RegisterWalletRequest;
import com.amar.wallet.dto.WalletResponse;
import com.amar.wallet.entity.LedgerEntry;
import com.amar.wallet.service.LedgerEntryService;
import com.amar.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/wallets")
public class WalletController {
    private final WalletService walletService;

    private final LedgerEntryService ledgerEntryService;

    public WalletController(WalletService walletService, LedgerEntryService ledgerEntryService) {
        this.walletService = walletService;
        this.ledgerEntryService = ledgerEntryService;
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

    @GetMapping("/{walletId}/ledger")
    public ResponseEntity<Page<LedgerEntryResponse>> ledgerEntryResponse(@PathVariable UUID walletId, @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) { //PathVariable fetches the wallet Id from the URL
        Page<LedgerEntryResponse> response = ledgerEntryService.getLedgerEntryResponse(walletId, pageable);
        return ResponseEntity.ok(response);
    }
}
