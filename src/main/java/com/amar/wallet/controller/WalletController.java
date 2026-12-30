package com.amar.wallet.controller;

import com.amar.wallet.dto.LedgerEntryResponse;
import com.amar.wallet.dto.RegisterWalletRequest;
import com.amar.wallet.dto.WalletResponse;
import com.amar.wallet.entity.LedgerEntry;
import com.amar.wallet.security.CustomUserDetails;
import com.amar.wallet.service.LedgerEntryService;
import com.amar.wallet.service.WalletService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    public ResponseEntity<WalletResponse> createWallet(@Valid @RequestBody RegisterWalletRequest request, @AuthenticationPrincipal CustomUserDetails currentUserDetails) {
        WalletResponse response = walletService.registerWallet(request, currentUserDetails.getUserId()); // send the incoming json data into the request mapping
        return ResponseEntity.status(HttpStatus.CREATED).body(response); // response got from the database
    }

    @GetMapping("{walletId}")
    public ResponseEntity<WalletResponse> getSpecificWallet(@PathVariable UUID walletId, @AuthenticationPrincipal CustomUserDetails currentUserDetails) {
        WalletResponse walletResponse = walletService.fetchSingleWallet(walletId, currentUserDetails.getUserId());
        return ResponseEntity.ok(walletResponse);
    }

    @GetMapping
    public ResponseEntity<List<WalletResponse>> getWalletByUser(@AuthenticationPrincipal CustomUserDetails currentUserDetails) {
        List<WalletResponse> userWalletResponse = walletService.getWalletsByUserId(currentUserDetails.getUserId());
        return ResponseEntity.ok(userWalletResponse);
    }

    @GetMapping("/{walletId}/ledger")
    public ResponseEntity<Page<LedgerEntryResponse>> ledgerEntryResponse(@PathVariable UUID walletId, @AuthenticationPrincipal CustomUserDetails currentUserDetails, @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) { //PathVariable fetches the wallet Id from the URL
        Page<LedgerEntryResponse> response = ledgerEntryService.getLedgerEntryResponse(walletId, currentUserDetails.getUserId(), pageable);
        return ResponseEntity.ok(response);
    }
}
