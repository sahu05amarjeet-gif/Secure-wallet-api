package com.amar.wallet.repository;

import com.amar.wallet.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

// Direct translation of SQL database
public interface UserRepository extends JpaRepository<User, UUID> {
    boolean existsByUserEmail(String userEmail); // public abstract by default

    boolean existsByUserName(String userName);

    boolean existsByUserPhoneNumber(String userPhoneNumber);

    Optional<User> findByUserEmail(String userEmail);

}
