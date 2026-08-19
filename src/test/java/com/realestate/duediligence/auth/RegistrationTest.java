package com.realestate.duediligence.auth;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.realestate.duediligence.auth.dto.RegisterRequest;
import com.realestate.duediligence.auth.dto.VerifyEmailRequest;
import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;
import com.realestate.duediligence.user.entity.User;
import com.realestate.duediligence.user.repository.UserRepository;
import com.realestate.duediligence.verification.repository.EmailVerificationTokenRepository;
import com.realestate.duediligence.verification.service.EmailVerificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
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
class RegistrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailVerificationService emailVerificationService;

    @Autowired
    private EmailVerificationTokenRepository verificationTokenRepository;

    @BeforeEach
    void setUp() {
        verificationTokenRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    @DisplayName("Should successfully register a new BUYER in PENDING_VERIFICATION state")
    void testSuccessfulRegistration() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .password("StrongPass123!")
                .confirmPassword("StrongPass123!")
                .phoneNumber("+1234567890")
                .role(Role.BUYER)
                .organizationName("Acme Corp")
                .acceptTerms(true)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("john.doe@example.com"))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.role").value("BUYER"))
                .andExpect(jsonPath("$.status").value("PENDING_VERIFICATION"))
                .andExpect(jsonPath("$.emailVerified").value(false));

        User user = userRepository.findByEmail("john.doe@example.com").orElse(null);
        assertThat(user).isNotNull();
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getRole()).isEqualTo(Role.BUYER);
        assertThat(user.getStatus()).isEqualTo(AccountStatus.PENDING_VERIFICATION);
        assertThat(user.isEmailVerified()).isFalse();
    }

    @Test
    @DisplayName("Should complete email verification and activate account")
    void testEmailVerificationWorkflow() throws Exception {
        User user = User.builder()
                .firstName("Verify")
                .lastName("Me")
                .email("verify.me@example.com")
                .passwordHash("hashedpass")
                .role(Role.BUYER)
                .status(AccountStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .build();
        user = userRepository.save(user);

        String rawToken = emailVerificationService.createVerificationToken(user);

        VerifyEmailRequest request = VerifyEmailRequest.builder()
                .token(rawToken)
                .build();

        mockMvc.perform(post("/api/v1/auth/verify-email")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailVerified").value(true))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        User verifiedUser = userRepository.findById(user.getId()).orElseThrow();
        assertThat(verifiedUser.isEmailVerified()).isTrue();
        assertThat(verifiedUser.getStatus()).isEqualTo(AccountStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should reject registration with duplicate email")
    void testDuplicateEmailRegistration() throws Exception {
        User existingUser = User.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@example.com")
                .passwordHash("hashedpass")
                .role(Role.BUYER)
                .status(AccountStatus.ACTIVE)
                .emailVerified(true)
                .build();
        userRepository.save(existingUser);

        RegisterRequest request = RegisterRequest.builder()
                .firstName("Jane")
                .lastName("Smith")
                .email("JANE.DOE@example.com")
                .password("StrongPass123!")
                .confirmPassword("StrongPass123!")
                .role(Role.BUYER)
                .acceptTerms(true)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").value("DUPLICATE_RESOURCE"));
    }

    @Test
    @DisplayName("Should forbid self-registration as ADMINISTRATOR")
    void testAdminSelfRegistrationForbidden() throws Exception {
        RegisterRequest request = RegisterRequest.builder()
                .firstName("Hacker")
                .lastName("Admin")
                .email("hacker.admin@example.com")
                .password("StrongPass123!")
                .confirmPassword("StrongPass123!")
                .role(Role.ADMINISTRATOR)
                .acceptTerms(true)
                .build();

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("BAD_REQUEST"));
    }
}
