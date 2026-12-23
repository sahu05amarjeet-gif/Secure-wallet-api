package com.amar.wallet.entity;

import com.amar.wallet.enums.WalletStatus;
import com.amar.wallet.exception.InsufficientBalanceException;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "wallets")
public class Wallet {
    protected Wallet() {}

    //Acts as an immutable parameterized constructor, JAVA stops generating hidden default constructor
    public Wallet(User user, String currency, String accountNo, WalletStatus walletStatus) {
        this.user = user;
        this.currency = currency;
        this.accountNo = accountNo;
        this.walletStatus = walletStatus;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID walletId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, updatable = false)
    private User user;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(nullable = false, length = 3, updatable = false)
    private String currency;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @Column(nullable = false)
    private Instant updatedAt;
    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private WalletStatus walletStatus;

    @Column(nullable = false, unique = true, length = 255, updatable = false)
    private String accountNo;

    // why here why not created this at service layer? Because it relies on Only one thing i.e Wallet, it doesnt require multiple db or row locking
    public void credit(BigDecimal amount) {
        if (amount == null ||  amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }
        if (this.balance.compareTo(amount) < 0) { // checks for the balance if the balance is not smaller than the amount
            throw new InsufficientBalanceException("Insufficient balance");
        }
        this.balance = this.balance.subtract(amount);
    }
    // Getters and setters

    public UUID getWalletId() {
        return walletId;
    }

    public User getUser() {
        return user;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getCurrency() {
        return currency;
    }


    public WalletStatus getWalletStatus() {
        return walletStatus;
    }

    public void setWalletStatus(WalletStatus walletStatus) {
        this.walletStatus = walletStatus;
    }

    public String getAccountNo() {
        return accountNo;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

}
