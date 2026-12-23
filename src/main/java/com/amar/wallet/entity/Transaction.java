package com.amar.wallet.entity;

import com.amar.wallet.enums.TransactionStatus;
import com.amar.wallet.enums.TransactionType;
import jakarta.persistence.*;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {
    protected Transaction() {
    }

    public Transaction(TransactionStatus transactionStatus, String transactionKey, User initiatedByUser, TransactionType transactionType, BigDecimal amount, String currency) {
        this.transactionStatus = transactionStatus;
        this.initiatedByUser = initiatedByUser;
        this.transactionKey = transactionKey;
        this.transactionType = transactionType;
        this.amount = amount;
        this.currency = currency;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID transactionId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TransactionType transactionType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    private TransactionStatus transactionStatus;

    @Column(nullable = false, unique = true, updatable = false)
    private String transactionKey;

    @Column(nullable = false, updatable = false)
    private Instant transactionTime;

    @PrePersist
    protected void transTime() {
        if (transactionTime == null) {
            transactionTime = Instant.now();
        }
    }

    @Column(nullable = false, precision = 19, scale = 4, updatable = false)
    private BigDecimal amount;

    @Column(nullable = false, updatable = false, length = 3)
    @Pattern(regexp = "^[A-Z]{3}$")
    private String currency;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "transaction_initiated_by_user", nullable = false, updatable = false)
    private User initiatedByUser;

    // Getters and setters
    public UUID getTransactionId() {
        return transactionId;
    }

    public TransactionType getTransactionType() {
        return transactionType;
    }


    public TransactionStatus getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(TransactionStatus transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public String getTransactionKey() {
        return transactionKey;
    }

    public Instant getTransactionTime() {
        return transactionTime;
    }

    public User getInitiatedByUser() {
        return initiatedByUser;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}
