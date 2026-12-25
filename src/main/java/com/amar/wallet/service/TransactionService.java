package com.amar.wallet.service;

import com.amar.wallet.dto.DepositRequest;
import com.amar.wallet.dto.TransactionResponse;
import com.amar.wallet.dto.TransferRequest;
import com.amar.wallet.entity.LedgerEntry;
import com.amar.wallet.entity.Transaction;
import com.amar.wallet.entity.Wallet;
import com.amar.wallet.enums.EntryType;
import com.amar.wallet.enums.TransactionStatus;
import com.amar.wallet.enums.TransactionType;
import com.amar.wallet.enums.WalletStatus;
import com.amar.wallet.exception.InactiveAccountException;
import com.amar.wallet.exception.ResourceNotFoundException;
import com.amar.wallet.exception.SelfTransferRejectionException;
import com.amar.wallet.repository.LedgerEntryRepository;
import com.amar.wallet.repository.TransactionRepository;
import com.amar.wallet.repository.WalletRepository;
import org.springframework.data.repository.query.Param;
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

    @Transactional
    public TransactionResponse transfer(String idempotencyKey, TransferRequest request) {
        // Fast-Fail check
        if (request.receiverWalletId() == null || request.senderWalletId() == null) {
            throw new ResourceNotFoundException("Receiver or Sender walletId can't be null");
        }

        if (request.receiverWalletId().equals(request.senderWalletId())) {
            throw new SelfTransferRejectionException("Enter a valid different walletId");
        }


        validateInput(request.amount(), idempotencyKey);

        BigDecimal amount = request.amount();
        String normalizedKey = idempotencyKey.strip();
        Optional<Transaction> checkingTxn = transactionRepository.findByTransactionKey(normalizedKey);

        if (checkingTxn.isPresent()) {return response(checkingTxn.get());}

        //Normalizing currency
        String normalizedCurrency = request.currency().strip().toUpperCase(Locale.ROOT);

        //Lock.. MOST IMP STEP.. Follow the order to prevent deadlock
        Wallet senderWallet;
        Wallet receiverWallet;
        if (request.senderWalletId().compareTo(request.receiverWalletId()) < 0) {
            senderWallet = walletRepository.findByIdForUpdate(request.senderWalletId()).orElseThrow(() -> new ResourceNotFoundException("Invalid senderId"));
            receiverWallet = walletRepository.findByIdForUpdate(request.receiverWalletId()).orElseThrow(() -> new ResourceNotFoundException("Invalid receiverId"));
        }
        else {
            receiverWallet = walletRepository.findByIdForUpdate(request.receiverWalletId()).orElseThrow(() -> new ResourceNotFoundException("Invalid receiverId"));
            senderWallet = walletRepository.findByIdForUpdate(request.senderWalletId()).orElseThrow(() -> new ResourceNotFoundException("Invalid senderId"));
        }

        validateStatusAndCurrency(senderWallet, receiverWallet, normalizedCurrency);
        senderWallet.debit(amount);
        receiverWallet.credit(amount);

        EntryType senderEntryType = EntryType.DEBIT;
        EntryType receiverEntryType = EntryType.CREDIT;

        TransactionStatus status = TransactionStatus.COMPLETED;
        TransactionType type = TransactionType.TRANSFER;

        Transaction newTransaction = new Transaction(status, idempotencyKey, senderWallet.getUser(), type, amount, normalizedCurrency);

        Transaction savedTransaction = transactionRepository.save(newTransaction);

        LedgerEntry newSenderEntry = new LedgerEntry(amount, senderEntryType, senderWallet, savedTransaction);
        LedgerEntry newReceiverEntry = new LedgerEntry(amount, receiverEntryType, receiverWallet, savedTransaction);

        ledgerEntryRepository.save(newSenderEntry);
        ledgerEntryRepository.save(newReceiverEntry);


        return response(savedTransaction);

    }

    private void validateStatusAndCurrency(Wallet senderWallet, Wallet receiverWallet, String normalizedCurrency) {
        WalletStatus walletStatus = WalletStatus.ACTIVATE;
        if (receiverWallet.getWalletStatus() != walletStatus) {
            throw new InactiveAccountException("receiverWallet account is not active");
        }

        if (senderWallet.getWalletStatus() != walletStatus) {
            throw new InactiveAccountException("senderWallet account is not active");
        }

        if (!normalizedCurrency.equals(receiverWallet.getCurrency())) {
            throw new IllegalArgumentException("Transfer currency does not match receiverWallet currency");
        }

        if (!normalizedCurrency.equals(senderWallet.getCurrency())) {
            throw new IllegalArgumentException("Transfer currency does not match senderWallet currency");
        }
    }

    private void validateInput(BigDecimal amount, String idempotencyKey) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }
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
