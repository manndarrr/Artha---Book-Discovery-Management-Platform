
package com.artha.service;

import com.artha.dto.auth.AuthResponse;
import com.artha.dto.auth.RegisterRequest;
import com.artha.entity.AccountRole;
import com.artha.entity.UserAccount;
import com.artha.repository.UserAccountRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserAccountRepository userAccountRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration details are required."
            );
        }

        if (request.displayName() == null
        || request.displayName().isBlank()
        || request.email() == null
        || request.email().isBlank()
        || request.password() == null
        || request.password().isBlank()) {

    throw new IllegalArgumentException(
            "Display name, email and password are required."
    );
        }

        String normalizedEmail = request.email()
                .trim()
                .toLowerCase(java.util.Locale.ROOT);

        if (userAccountRepository.existsByEmailIgnoreCase(
                normalizedEmail
        )) {
            throw new IllegalArgumentException(
                    "An account with this email already exists."
            );
        }

        UserAccount account = new UserAccount();

        account.setDisplayName(request.displayName().trim());
        account.setEmail(normalizedEmail);
        account.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        // Public registration can only create standard USER accounts.
        account.getRoles().add(AccountRole.USER);

        account.setEnabled(true);

        UserAccount savedAccount =
                userAccountRepository.save(account);

        return new AuthResponse(
                savedAccount.getId(),
                savedAccount.getEmail(),
                savedAccount.getDisplayName(),
                AccountRole.USER.name(),
                "Your Artha account has been created successfully."
        );
    }
}
