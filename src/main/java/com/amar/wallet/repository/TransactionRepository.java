package com.amar.wallet.repository;

import com.amar.wallet.entity.Transaction;
import com.amar.wallet.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    Optional<Transaction> findByTransactionKey(String transactionKey); // right call for idempotence lookup, since key may or may not exist
    Page<Transaction> findByInitiatedByUser_UserId(UUID userId, Pageable pageable);
}
