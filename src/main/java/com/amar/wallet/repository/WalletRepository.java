package com.amar.wallet.repository;

import com.amar.wallet.entity.User;
import com.amar.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {
    boolean existsByUser_UserIdAndCurrency(UUID userId, String currency);
    boolean existsByAccountNo(String accountNo);
    List<Wallet> findByUser_UserId(UUID userId);
}

