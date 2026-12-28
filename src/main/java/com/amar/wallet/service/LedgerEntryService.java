package com.amar.wallet.service;

import com.amar.wallet.dto.LedgerEntryResponse;
import com.amar.wallet.entity.LedgerEntry;
import com.amar.wallet.exception.ResourceNotFoundException;
import com.amar.wallet.repository.LedgerEntryRepository;
import com.amar.wallet.repository.WalletRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class LedgerEntryService {
    private final LedgerEntryRepository ledgerEntryRepository;
    private final WalletRepository walletRepository;

    public LedgerEntryService(LedgerEntryRepository ledgerEntryRepository, WalletRepository walletRepository) {
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.walletRepository = walletRepository;
    }

    @Transactional(readOnly = true)
    public Page<LedgerEntryResponse> getLedgerEntryResponse(UUID walletId, Pageable pageable) {
        // Fast-fail check
        if (!walletRepository.existsById(walletId)) {
            throw new ResourceNotFoundException("WalletId not found");
        }
        Page<LedgerEntry> entryPage = ledgerEntryRepository.findByWallet_WalletId(walletId, pageable);
        return entryPage.map(this::mapToResponse);
    }

    private LedgerEntryResponse mapToResponse(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getId(),
                entry.getAmount(),
                entry.getEntryType(),
                entry.getWallet().getWalletId(),
                entry.getTransaction().getTransactionId(),
                entry.getTransaction().getTransactionType(),
                entry.getTransaction().getCurrency(),
                entry.getCreatedAt()
        );
    }
}
