package com.amar.wallet.entity;

import com.amar.wallet.enums.TransactionStatus;
import com.amar.wallet.enums.TransactionType;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {
    protected Transaction() {}

    public Transaction(TransactionStatus transactionStatus, String transactionKey, User initiatedByUser, TransactionType transactionType) {
        this.transactionStatus = transactionStatus;
        this.initiatedByUser = initiatedByUser;
        this.transactionKey = transactionKey;
        this.transactionType = transactionType;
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
}
