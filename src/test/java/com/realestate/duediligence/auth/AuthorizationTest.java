package com.realestate.duediligence.auth;

import com.realestate.duediligence.auth.security.JwtTokenProvider;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthorizationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    private User createUser(String email, Role role) {
        User user = User.builder()
                .firstName("Role")
                .lastName("Test")
                .email(email)
                .passwordHash(passwordEncoder.encode("ValidPass123!"))
                .role(role)
                .status(AccountStatus.ACTIVE)
                .build();
        return userRepository.save(user);
    }

    @Test
    @DisplayName("Should deny unauthenticated user from accessing protected profile endpoint")
    void testUnauthenticatedAccess() throws Exception {
        mockMvc.perform(get("/api/v1/users/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    @DisplayName("Should allow authenticated BUYER user to access own profile")
    void testBuyerAccessOwnProfile() throws Exception {
        User buyer = createUser("buyer@example.com", Role.BUYER);
        String token = tokenProvider.generateToken(buyer.getId(), buyer.getEmail(), buyer.getRole());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("buyer@example.com"))
                .andExpect(jsonPath("$.role").value("BUYER"));
    }

    @Test
    @DisplayName("Should forbid BUYER from accessing administrator endpoint")
    void testBuyerForbiddenFromAdminEndpoint() throws Exception {
        User buyer = createUser("buyer@example.com", Role.BUYER);
        String token = tokenProvider.generateToken(buyer.getId(), buyer.getEmail(), buyer.getRole());

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    @DisplayName("Should allow ADMINISTRATOR to access admin user management endpoint")
    void testAdminAccessAdminEndpoint() throws Exception {
        User admin = createUser("admin@example.com", Role.ADMINISTRATOR);
        String token = tokenProvider.generateToken(admin.getId(), admin.getEmail(), admin.getRole());

        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").exists());
    }
}
