package com.amar.wallet.entity;

import com.amar.wallet.enums.AccountStatus;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "users")
public class User {
    protected User() {} // just instantiates an empty User object, and then Hibernate populates the private fields from the database columns afterward using reflection.
    // created because we want to access this constructor from another package, inside the Service layer.
    public User(String userName, LocalDate dob, String userPhoneNumber, String userEmail, AccountStatus accountStatus, String passwordHash) {
        this.userName = userName;
        this.dob = dob;
        this.userPhoneNumber = userPhoneNumber;
        this.userEmail = userEmail;
        this.accountStatus = accountStatus;
        this.passwordHash = passwordHash;
    }
    //user_id
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID userId;

    //user_name
    @Column(nullable = false, unique = true, length = 30)
    private String userName;

    //date-of-birth
    @Column(nullable = false)
    private LocalDate dob;

    //phone_num
    @Column(unique = true, length = 20)
    private String userPhoneNumber;

    //user_email
    @Column(nullable = false, unique = true, length = 255)
    private String userEmail;

    // account status
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private AccountStatus accountStatus;

    //password
    @Column(nullable = false, length = 255)
    private String passwordHash;

    //created_at
    @Column(nullable = false, updatable = false)
    private Instant createdAt;
    @PrePersist // execute this method before inserting a new record
    protected void onCreated() {
        if (createdAt == null) { // checks whether you have already assigned a timestamp
            createdAt = Instant.now();
        }
    } // This gets executed when JPA persists new entity, not when the existing user is updated

    public UUID getUserId() {
        return userId;
    }


    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getUserPhoneNumber() {
        return userPhoneNumber;
    }

    public void setUserPhoneNumber(String userPhoneNumber) {
        this.userPhoneNumber = userPhoneNumber;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
