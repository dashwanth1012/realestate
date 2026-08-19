package com.realestate.duediligence.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realestate.duediligence.auth.dto.LoginRequest;
import com.realestate.duediligence.auth.dto.RefreshTokenRequest;
import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;
import com.realestate.duediligence.user.entity.User;
import com.realestate.duediligence.user.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LoginTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    private User createTestUser(AccountStatus status) {
        User user = User.builder()
                .firstName("Test")
                .lastName("User")
                .email("test.user@example.com")
                .passwordHash(passwordEncoder.encode("ValidPass123!"))
                .role(Role.BUYER)
                .status(status)
                .emailVerified(status == AccountStatus.ACTIVE)
                .build();
        return userRepository.save(user);
    }

    @Test
    @DisplayName("Should successfully authenticate active user with valid credentials and return Access & Refresh Tokens")
    void testValidLogin() throws Exception {
        createTestUser(AccountStatus.ACTIVE);

        LoginRequest request = LoginRequest.builder()
                .email("test.user@example.com")
                .password("ValidPass123!")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.user.email").value("test.user@example.com"));
    }

    @Test
    @DisplayName("Should lock account after 5 consecutive failed login attempts")
    void testAccountLockoutAfter5FailedAttempts() throws Exception {
        User user = createTestUser(AccountStatus.ACTIVE);

        LoginRequest badRequest = LoginRequest.builder()
                .email("test.user@example.com")
                .password("WrongPassword123!")
                .build();

        // 4 failed attempts -> 401 Unauthorized
        for (int i = 1; i <= 4; i++) {
            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(badRequest)))
                    .andExpect(status().isUnauthorized());
        }

        // 5th failed attempt -> account becomes LOCKED (403 Forbidden)
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(badRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCOUNT_STATUS_ERROR"));

        User lockedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(lockedUser.getStatus()).isEqualTo(AccountStatus.LOCKED);
        assertThat(lockedUser.getFailedLoginAttempts()).isEqualTo(5);
        assertThat(lockedUser.getLockExpiration()).isNotNull();
    }

    @Test
    @DisplayName("Should rotate refresh token on refresh endpoint")
    void testRefreshTokenRotation() throws Exception {
        createTestUser(AccountStatus.ACTIVE);

        LoginRequest loginReq = LoginRequest.builder()
                .email("test.user@example.com")
                .password("ValidPass123!")
                .build();

        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andReturn();

        String responseBody = loginResult.getResponse().getContentAsString();
        String initialRefreshToken = objectMapper.readTree(responseBody).get("refreshToken").asText();

        RefreshTokenRequest refreshReq = RefreshTokenRequest.builder()
                .refreshToken(initialRefreshToken)
                .build();

        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.refreshToken").exists())
                .andReturn();

        String newRefreshToken = objectMapper.readTree(refreshResult.getResponse().getContentAsString()).get("refreshToken").asText();
        assertThat(newRefreshToken).isNotEqualTo(initialRefreshToken);

        // Reusing the old initial refresh token should fail (rotated/revoked)
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(refreshReq)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }

    @Test
    @DisplayName("Should reject login when account status is PENDING_VERIFICATION")
    void testPendingVerificationAccountLogin() throws Exception {
        createTestUser(AccountStatus.PENDING_VERIFICATION);

        LoginRequest request = LoginRequest.builder()
                .email("test.user@example.com")
                .password("ValidPass123!")
                .build();

        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCOUNT_STATUS_ERROR"));
    }
}
