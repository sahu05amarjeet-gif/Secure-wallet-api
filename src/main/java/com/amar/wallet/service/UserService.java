package com.amar.wallet.service;

import com.amar.wallet.dto.RegisterUserRequest;
import com.amar.wallet.dto.UserResponse;
import com.amar.wallet.entity.User;
import com.amar.wallet.enums.AccountStatus;
import com.amar.wallet.exception.DuplicateResourceException;
import com.amar.wallet.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Locale;

@Service
// This handles the main business logic
public class UserService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;


    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // request = User entered original value
    // userRepository directly runs this request to confirm its uniqueness
    @Transactional
    public UserResponse registerUser(RegisterUserRequest request) {
        String updatedUserName = request.userName().strip();
        String transformedEmail = request.userEmail().toLowerCase(Locale.ROOT).strip();

        if (userRepository.existsByUserEmail(transformedEmail)) {
            throw new DuplicateResourceException("This email " + transformedEmail + " already exists");
        }
        if (userRepository.existsByUserName(updatedUserName)) {
            throw new DuplicateResourceException("This username " + updatedUserName + " already exists");
        }

        String modifiedPhoneNumber;
        if (request.userPhoneNumber() == null || request.userPhoneNumber().isBlank()) {
            modifiedPhoneNumber = null;
        } else {
            modifiedPhoneNumber = request.userPhoneNumber().strip();
            if (userRepository.existsByUserPhoneNumber(modifiedPhoneNumber)) {
                throw new DuplicateResourceException("This phone number " + modifiedPhoneNumber + " already exists");
            }
        }
        String rawUserPassword = request.password();
        String hashedUserPassword = passwordEncoder.encode(rawUserPassword);
        LocalDate userDob = request.dob();
        AccountStatus userAccountStatus = AccountStatus.ACTIVATE;

        User newUser = new User(updatedUserName, userDob, modifiedPhoneNumber, transformedEmail, userAccountStatus, hashedUserPassword);

        User savedUser = userRepository.save(newUser);
        return new UserResponse(
                savedUser.getUserId(),
                savedUser.getUserName(),
                savedUser.getDob(),
                savedUser.getUserPhoneNumber(),
                savedUser.getUserEmail(),
                savedUser.getAccountStatus(),
                savedUser.getCreatedAt()
        );
    }
}
