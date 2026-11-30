
package com.artha.service;

import com.artha.dto.auth.AuthResponse;
import com.artha.dto.auth.RegisterRequest;
import com.artha.entity.AccountRole;
import com.artha.entity.UserAccount;
import com.artha.repository.UserAccountRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserAccountRepository userAccountRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @Test
    void shouldRegisterUserSuccessfully() {

        RegisterRequest request = new RegisterRequest(
                "Mandar",
                "Mandar@Example.com",
                "SecurePass123"
        );

        when(userAccountRepository.existsByEmailIgnoreCase(
                "mandar@example.com"
        )).thenReturn(false);

        when(passwordEncoder.encode("SecurePass123"))
                .thenReturn("bcrypt-hashed-password");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        ArgumentCaptor<UserAccount> captor =
                ArgumentCaptor.forClass(UserAccount.class);

        verify(userAccountRepository).save(captor.capture());

        UserAccount savedAccount = captor.getValue();

        assertEquals("mandar@example.com", savedAccount.getEmail());
        assertEquals("Mandar", savedAccount.getDisplayName());

        assertEquals(
                "bcrypt-hashed-password",
                savedAccount.getPasswordHash()
        );

        assertTrue(savedAccount.getRoles().contains(AccountRole.USER));
        assertFalse(savedAccount.getRoles().contains(AccountRole.ADMIN));
        assertTrue(savedAccount.isEnabled());

        assertEquals("mandar@example.com", response.email());
        assertEquals("USER", response.role());

        verify(passwordEncoder).encode("SecurePass123");
    }

    @Test
    void shouldRejectDuplicateEmail() {

        RegisterRequest request = new RegisterRequest(
                "Mandar",
                "mandar@example.com",
                "SecurePass123"
        );

        when(userAccountRepository.existsByEmailIgnoreCase(
                "mandar@example.com"
        )).thenReturn(true);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        verify(userAccountRepository, never())
                .save(any(UserAccount.class));

        verify(passwordEncoder, never())
                .encode(anyString());
    }

    @Test
    void shouldNormalizeEmailBeforeRegistration() {

        RegisterRequest request = new RegisterRequest(
                "Mandar",
                "  MANDAR@EXAMPLE.COM  ",
                "SecurePass123"
        );

        when(userAccountRepository.existsByEmailIgnoreCase(
                "mandar@example.com"
        )).thenReturn(false);

        when(passwordEncoder.encode("SecurePass123"))
                .thenReturn("bcrypt-hashed-password");

        when(userAccountRepository.save(any(UserAccount.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        assertEquals("mandar@example.com", response.email());

        verify(userAccountRepository)
                .existsByEmailIgnoreCase("mandar@example.com");
    }

    @Test
    void shouldRejectNullRegistrationRequest() {

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(null)
        );

        verifyNoInteractions(userAccountRepository);
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void shouldRejectMissingRegistrationFields() {

        RegisterRequest request = new RegisterRequest(
                "Mandar",
                "",
                "SecurePass123"
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register(request)
        );

        verifyNoInteractions(passwordEncoder);

        verify(userAccountRepository, never())
                .save(any(UserAccount.class));
    }
}
