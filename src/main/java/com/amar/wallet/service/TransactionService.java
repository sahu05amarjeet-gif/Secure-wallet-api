package com.amar.wallet.service;

import com.amar.wallet.dto.DepositRequest;
import com.amar.wallet.dto.TransactionResponse;
import com.amar.wallet.entity.LedgerEntry;
import com.amar.wallet.entity.Transaction;
import com.amar.wallet.entity.Wallet;
import com.amar.wallet.enums.EntryType;
import com.amar.wallet.enums.TransactionStatus;
import com.amar.wallet.enums.TransactionType;
import com.amar.wallet.enums.WalletStatus;
import com.amar.wallet.exception.InactiveAccountException;
import com.amar.wallet.exception.ResourceNotFoundException;
import com.amar.wallet.repository.LedgerEntryRepository;
import com.amar.wallet.repository.TransactionRepository;
import com.amar.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Optional;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;

    private final WalletRepository walletRepository;

    private final LedgerEntryRepository ledgerEntryRepository;

    public TransactionService(TransactionRepository transactionRepository, WalletRepository walletRepository, LedgerEntryRepository ledgerEntryRepository) {
        this.transactionRepository = transactionRepository;
        this.walletRepository = walletRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
    }

    @Transactional
    public TransactionResponse registerDeposit(String idempotencyKey, DepositRequest request) {
        // Check if the key entered by the user is same if same return it immediately because due to network glitch the server might be sending the same key again we shouldn't let it pass by or touch the wallet again to make the payment
        // Fast - Fail method, Bad Path
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency Key is required");
        }
        if (request.amount() == null || request.amount().compareTo(BigDecimal.ZERO) <= 0) { // This checks that the method should always be greater than the 0, even not equals to 0.
            throw new IllegalArgumentException("Invalid amount");
        }

        //Happy path
        BigDecimal amount = request.amount(); // The amount I want to deposit.
        String normalizedIdempotencyKey = idempotencyKey.strip();
        Optional<Transaction> existingTxn = transactionRepository.findByTransactionKey(normalizedIdempotencyKey);

        if (existingTxn.isPresent()) { // If my transaction key is present then immediately return it. No further scanning.
            return response(existingTxn.get());
        }

        String normalizedCurrency = request.currency().toUpperCase(Locale.ROOT).strip();

        //Pessimistic lock
        Wallet wallet = walletRepository.findByIdForUpdate(request.walletId()).orElseThrow(() -> new ResourceNotFoundException("Wallet Id not found"));

        //Guard check
        WalletStatus walletStatus = WalletStatus.ACTIVATE;
        if (wallet.getWalletStatus() != walletStatus) {
            throw new InactiveAccountException("Account is not active");
        }

        if (!wallet.getCurrency().equals(normalizedCurrency)) {
            throw new IllegalArgumentException("Deposit currency does not match wallet currency");
        }

        wallet.credit(amount);

        EntryType entryType = EntryType.CREDIT;

        TransactionStatus status = TransactionStatus.COMPLETED;
        TransactionType type = TransactionType.DEPOSIT;


        Transaction newTransaction = new Transaction(status, normalizedIdempotencyKey, wallet.getUser(), type, amount, normalizedCurrency);
        Transaction savedTransaction = transactionRepository.save(newTransaction);

        LedgerEntry newEntry = new LedgerEntry(amount, entryType, wallet, savedTransaction); //Store the saved transaction
        ledgerEntryRepository.save(newEntry);

        return response(savedTransaction);
    }

    private TransactionResponse response(Transaction transaction) {
        return new TransactionResponse(
                transaction.getTransactionId(),
                transaction.getTransactionType(),
                transaction.getTransactionStatus(),
                transaction.getTransactionTime(),
                transaction.getAmount(),
                transaction.getCurrency(),
                transaction.getTransactionKey()
        );
    }

}
