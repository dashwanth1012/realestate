package com.realestate.duediligence.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realestate.duediligence.auth.dto.ChangePasswordRequest;
import com.realestate.duediligence.auth.dto.ForgotPasswordRequest;
import com.realestate.duediligence.auth.dto.ResetPasswordRequest;
import com.realestate.duediligence.auth.security.JwtTokenProvider;
import com.realestate.duediligence.password.service.PasswordResetService;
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
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PasswordManagementTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private PasswordResetService passwordResetService;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    private User createTestUser() {
        User user = User.builder()
                .firstName("Alice")
                .lastName("Smith")
                .email("alice@example.com")
                .passwordHash(passwordEncoder.encode("OriginalPass123!"))
                .role(Role.BUYER)
                .status(AccountStatus.ACTIVE)
                .build();
        return userRepository.save(user);
    }

    @Test
    @DisplayName("Should successfully change password when current password is valid")
    void testSuccessfulChangePassword() throws Exception {
        User user = createTestUser();
        String token = tokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());

        ChangePasswordRequest request = ChangePasswordRequest.builder()
                .currentPassword("OriginalPass123!")
                .newPassword("UpdatedPass456!")
                .confirmNewPassword("UpdatedPass456!")
                .build();

        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password changed successfully"));

        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("UpdatedPass456!", updatedUser.getPasswordHash())).isTrue();
    }

    @Test
    @DisplayName("Should return generic response on forgot password request regardless of email presence")
    void testForgotPasswordEnumerationSafety() throws Exception {
        ForgotPasswordRequest request = ForgotPasswordRequest.builder()
                .email("nonexistent.email@example.com")
                .build();

        mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("If an account exists for this email, password reset instructions will be sent."));
    }

    @Test
    @DisplayName("Should reset password using valid single-use reset token and forbid token reuse")
    void testResetPasswordWorkflow() throws Exception {
        User user = createTestUser();
        String rawResetToken = passwordResetService.createResetToken(user);

        ResetPasswordRequest request = ResetPasswordRequest.builder()
                .token(rawResetToken)
                .newPassword("BrandNewPass789!")
                .confirmNewPassword("BrandNewPass789!")
                .build();

        // First reset attempt should succeed
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        User updatedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(passwordEncoder.matches("BrandNewPass789!", updatedUser.getPasswordHash())).isTrue();

        // Second reset attempt with same token should fail (single-use)
        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }
}
