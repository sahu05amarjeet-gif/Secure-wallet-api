package com.amar.wallet.repository;

import com.amar.wallet.entity.LedgerEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, UUID> {
    @EntityGraph(attributePaths = "transaction")
    Page<LedgerEntry> findByWallet_WalletId(UUID walletId, Pageable pageable);
}
