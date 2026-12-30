package com.amar.wallet.service;

import com.amar.wallet.dto.RegisterWalletRequest;
import com.amar.wallet.dto.WalletResponse;
import com.amar.wallet.entity.User;
import com.amar.wallet.entity.Wallet;
import com.amar.wallet.enums.AccountStatus;
import com.amar.wallet.enums.WalletStatus;
import com.amar.wallet.exception.DuplicateResourceException;
import com.amar.wallet.exception.ResourceNotFoundException;
import com.amar.wallet.exception.InactiveAccountException;
import com.amar.wallet.repository.UserRepository;
import com.amar.wallet.repository.WalletRepository;
import com.amar.wallet.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class WalletService {
    private final WalletRepository walletRepository;

    private final UserRepository userRepository;

    private static final SecureRandom RANDOM = new SecureRandom(); // So no one can change it

    public WalletService(WalletRepository walletRepository, UserRepository userRepository) {
        this.walletRepository = walletRepository;
        this.userRepository = userRepository;
    }


    private String generateAccountNumber() {
        String accountNumber;
        do {
            long digits = RANDOM.nextLong(1_000_000_000L, 10_000_000_000L);
            accountNumber = "WLT-" + digits;
        } while(walletRepository.existsByAccountNo(accountNumber));
        return accountNumber;
    }
    //Why this method? : Because when the user enters its walletId, I can show them object returned by it, its not creating of new obj its just fetching and displaying the result
    @Transactional(readOnly = true)
    public WalletResponse fetchSingleWallet(UUID walletId, UUID userId) { //Get request fetches the Id from the URL and then searched inside repo
        Wallet wallet = walletRepository.findById(walletId).orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));
        if (!wallet.getUser().getUserId().equals(userId)){ //.equals() compares the UUID's value, while != compares the object's memory reference
            throw new ResourceNotFoundException("Wallet not found");
        }
        return savedWalletResponse(wallet);
    }

    //When the app doesnt know users walletId so it just lists all the Wallets belonging to that specific user, it should be a list of all the wallets
    @Transactional(readOnly = true)
    public List<WalletResponse> getWalletsByUserId(UUID userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Invalid UserId");
        }
        List<Wallet> wallets = walletRepository.findByUser_UserId(userId); //Find all the wallets belonging the userId
        List<WalletResponse> walletResponses = new ArrayList<>(); //an empty wallet to return
        for (Wallet wallet : wallets) {
            walletResponses.add(savedWalletResponse(wallet)); // Loop through all the wallet inside the wallets, convert them to Wallet
        }
        return walletResponses;
    }

    @Transactional
    public WalletResponse registerWallet(RegisterWalletRequest request, UUID userId) {
        String updatedCurrency = request.currency().toUpperCase(Locale.ROOT).strip();

        User user = userRepository.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User with this Id is not found"));

        AccountStatus status = AccountStatus.ACTIVATE;

        if (user.getAccountStatus() != status) {
            throw new InactiveAccountException("User account is not active");
        }

        if (walletRepository.existsByUser_UserIdAndCurrency(userId, updatedCurrency)) {
            throw new DuplicateResourceException("Wallet with same User Id and Currency already exists");
        }

        WalletStatus walletStatus = WalletStatus.ACTIVATE;
        String accountNo = generateAccountNumber();

        Wallet newWallet = new Wallet(user, updatedCurrency, accountNo, walletStatus);

        Wallet savedWallet = walletRepository.save(newWallet);
        return savedWalletResponse(savedWallet);
    }
    private WalletResponse savedWalletResponse(Wallet wallet) {
        return new WalletResponse(
                wallet.getWalletId(),
                wallet.getUser().getUserId(),
                wallet.getBalance(),
                wallet.getCurrency(),
                wallet.getCreatedAt(),
                wallet.getUpdatedAt(),
                wallet.getWalletStatus()
        );
    }
}
