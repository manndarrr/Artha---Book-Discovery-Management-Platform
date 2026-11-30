
package com.artha.controller;

import com.artha.entity.AccountRole;
import com.artha.entity.UserAccount;
import com.artha.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

@SpringBootTest
@AutoConfigureMockMvc
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void shouldRegisterUserWithEncodedPasswordAndUserRole() throws Exception {

        String email = "integration-" + UUID.randomUUID() + "@artha.test";
        String password = "SecurePassword123";

        mockMvc.perform(post("/api/auth/register")
                        .with(csrf())
                        .param("displayName", "Integration Tester")
                        .param("email", email)
                        .param("password", password))
                .andExpect(redirectedUrl("/login?registered"));

        UserAccount account = userAccountRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new AssertionError("Registered account was not found"));

        assertEquals("Integration Tester", account.getDisplayName());
        assertNotEquals(password, account.getPasswordHash());
        assertTrue(passwordEncoder.matches(password, account.getPasswordHash()));
        assertTrue(account.getRoles().contains(AccountRole.USER));
        assertFalse(account.getRoles().contains(AccountRole.ADMIN));
        assertTrue(account.isEnabled());
    }
  
    @Test
    void shouldAuthenticateRegisteredUserAndCreateSession() throws Exception {
    
        String email = "login-" + UUID.randomUUID() + "@artha.test";
        String password = "SecurePassword123";
    
        // Create a user directly in the database.
        UserAccount account = new UserAccount();
        account.setDisplayName("Login Tester");
        account.setEmail(email);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRoles(java.util.Set.of(AccountRole.USER));
        account.setEnabled(true);
    
        userAccountRepository.save(account);
    
        // Submit login credentials.
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", email)
                        .param("password", password))
                .andExpect(redirectedUrl("/"));
    
    }

    @Test
    void shouldRejectUnauthenticatedAccessToProtectedRoutes() throws Exception {
    
        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .get("/profile")
                )
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers
                                .status().is3xxRedirection()
                )
                .andExpect(
                        org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .redirectedUrl("/login")
                );
    }

    @Test
    void shouldLogoutUserAndInvalidateSession() throws Exception {
    
        String email = "logout-" + UUID.randomUUID() + "@artha.test";
        String password = "SecurePassword123";
    
        UserAccount account = new UserAccount();
        account.setDisplayName("Logout Tester");
        account.setEmail(email);
        account.setPasswordHash(passwordEncoder.encode(password));
        account.setRoles(java.util.Set.of(AccountRole.USER));
        account.setEnabled(true);
    
        userAccountRepository.save(account);
    
        var loginResult = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("email", email)
                        .param("password", password))
                .andExpect(redirectedUrl("/"))
                .andReturn();
    
        org.springframework.mock.web.MockHttpSession session =
                (org.springframework.mock.web.MockHttpSession)
                        loginResult.getRequest().getSession(false);
    
        assertNotNull(session, "Authenticated session should exist");
    
        mockMvc.perform(post("/logout")
                        .session(session)
                        .with(csrf()))
                .andExpect(redirectedUrl("/login?logout"));
    
        assertThrows(
                IllegalStateException.class,
                session::getAttributeNames,
                "Session should be invalidated after logout"
        );
    }
}
