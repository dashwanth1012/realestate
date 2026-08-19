package com.realestate.duediligence.auth.service;

import com.realestate.duediligence.audit.entity.AuditEventType;
import com.realestate.duediligence.audit.service.AuditLogService;
import com.realestate.duediligence.auth.dto.*;
import com.realestate.duediligence.auth.security.JwtTokenProvider;
import com.realestate.duediligence.exception.*;
import com.realestate.duediligence.password.service.PasswordResetService;
import com.realestate.duediligence.refreshtoken.entity.RefreshToken;
import com.realestate.duediligence.refreshtoken.service.RefreshTokenService;
import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;
import com.realestate.duediligence.user.entity.User;
import com.realestate.duediligence.user.repository.UserRepository;
import com.realestate.duediligence.user.service.UserService;
import com.realestate.duediligence.verification.service.EmailVerificationService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private static final Set<Role> ALLOWED_SELF_REGISTRATION_ROLES = EnumSet.of(
            Role.BUYER,
            Role.REAL_ESTATE_AGENT,
            Role.LEGAL_REVIEWER,
            Role.FINANCIAL_INSTITUTION
    );

    private final UserRepository userRepository;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuditLogService auditLogService;
    private final PasswordResetService passwordResetService;
    private final EmailVerificationService emailVerificationService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UserRepository userRepository,
            UserService userService,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider tokenProvider,
            AuditLogService auditLogService,
            PasswordResetService passwordResetService,
            EmailVerificationService emailVerificationService,
            RefreshTokenService refreshTokenService
    ) {
        this.userRepository = userRepository;
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
        this.auditLogService = auditLogService;
        this.passwordResetService = passwordResetService;
        this.emailVerificationService = emailVerificationService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public SafeUserDto register(RegisterRequest request, HttpServletRequest servletRequest) {
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new PasswordPolicyException("Password and confirm password do not match");
        }

        if (!ALLOWED_SELF_REGISTRATION_ROLES.contains(request.getRole())) {
            throw new IllegalArgumentException("Registration with role " + request.getRole() + " is forbidden via public registration");
        }

        String normalizedEmail = request.getEmail().toLowerCase().trim();
        if (userRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("An account already exists with email: " + normalizedEmail);
        }

        User user = User.builder()
                .firstName(request.getFirstName().trim())
                .lastName(request.getLastName().trim())
                .email(normalizedEmail)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phoneNumber(request.getPhoneNumber() != null ? request.getPhoneNumber().trim() : null)
                .role(request.getRole())
                .organizationName(request.getOrganizationName() != null ? request.getOrganizationName().trim() : null)
                .status(AccountStatus.PENDING_VERIFICATION)
                .emailVerified(false)
                .failedLoginAttempts(0)
                .build();

        User savedUser = userRepository.save(user);

        String verificationToken = emailVerificationService.createVerificationToken(savedUser);
        log.info("Generated email verification token for {}: {}", normalizedEmail, verificationToken);

        auditLogService.logEvent(
                savedUser.getId(),
                AuditEventType.USER_REGISTERED,
                "User registered with role: " + savedUser.getRole() + " (Pending Email Verification)",
                servletRequest
        );

        return userService.toSafeUserDto(savedUser);
    }

    @Transactional
    public SafeUserDto verifyEmail(VerifyEmailRequest request, HttpServletRequest servletRequest) {
        User user = emailVerificationService.verifyEmail(request.getToken());

        auditLogService.logEvent(
                user.getId(),
                AuditEventType.EMAIL_VERIFIED,
                "Email verified successfully. Account status activated.",
                servletRequest
        );

        return userService.toSafeUserDto(user);
    }

    @Transactional
    public String resendVerification(ResendVerificationRequest request, HttpServletRequest servletRequest) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        Optional<User> userOptional = userRepository.findByEmail(normalizedEmail);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (!user.isEmailVerified() && user.getStatus() == AccountStatus.PENDING_VERIFICATION) {
                String token = emailVerificationService.createVerificationToken(user);
                log.info("Resent email verification token for {}: {}", normalizedEmail, token);
                auditLogService.logEvent(
                        user.getId(),
                        AuditEventType.EMAIL_VERIFICATION_RESENT,
                        "Email verification token resent",
                        servletRequest
                );
            }
        }

        return "If an account pending verification exists for this email, a new verification link has been sent.";
    }

    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest servletRequest) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();

        Optional<User> userOptional = userRepository.findByEmail(normalizedEmail);
        if (userOptional.isEmpty()) {
            auditLogService.logEvent(
                    null,
                    AuditEventType.LOGIN_FAILED,
                    "Login failed: Email not found (" + normalizedEmail + ")",
                    servletRequest
            );
            throw new InvalidCredentialsException("Invalid email or password");
        }

        User user = userOptional.get();

        // Check if account lock has expired
        if (user.getStatus() == AccountStatus.LOCKED && user.isLockExpired()) {
            user.setStatus(user.isEmailVerified() ? AccountStatus.ACTIVE : AccountStatus.PENDING_VERIFICATION);
            user.resetFailedLoginAttempts();
            user = userRepository.save(user);
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.incrementFailedLoginAttempts();
            if (user.getFailedLoginAttempts() >= 5) {
                user.setStatus(AccountStatus.LOCKED);
                user.setLockExpiration(Instant.now().plus(15, ChronoUnit.MINUTES));
                userRepository.save(user);

                auditLogService.logEvent(
                        user.getId(),
                        AuditEventType.ACCOUNT_LOCKED,
                        "Account locked due to 5 consecutive failed login attempts",
                        servletRequest
                );
                throw new AccountStatusException("Account locked due to multiple failed login attempts. Please try again after 15 minutes.");
            }
            userRepository.save(user);

            auditLogService.logEvent(
                    user.getId(),
                    AuditEventType.LOGIN_FAILED,
                    "Login failed: Invalid password (Attempt " + user.getFailedLoginAttempts() + "/5)",
                    servletRequest
            );
            throw new InvalidCredentialsException("Invalid email or password");
        }

        if (user.getStatus() == AccountStatus.PENDING_VERIFICATION) {
            auditLogService.logEvent(
                    user.getId(),
                    AuditEventType.LOGIN_FAILED,
                    "Login blocked: Email pending verification",
                    servletRequest
            );
            throw new AccountStatusException("Account email is pending verification. Please verify your email before logging in.");
        }

        if (user.getStatus() != AccountStatus.ACTIVE) {
            auditLogService.logEvent(
                    user.getId(),
                    AuditEventType.LOGIN_FAILED,
                    "Login blocked due to account status: " + user.getStatus(),
                    servletRequest
            );
            throw new AccountStatusException("Account is currently " + user.getStatus() + ". Login restricted.");
        }

        user.resetFailedLoginAttempts();
        user.setLastLoginAt(Instant.now());
        User updatedUser = userRepository.save(user);

        String accessToken = tokenProvider.generateToken(updatedUser.getId(), updatedUser.getEmail(), updatedUser.getRole());
        String refreshToken = refreshTokenService.createRefreshToken(updatedUser);

        auditLogService.logEvent(
                updatedUser.getId(),
                AuditEventType.USER_LOGIN,
                "User successfully authenticated",
                servletRequest
        );

        return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs())
                .user(userService.toSafeUserDto(updatedUser))
                .build();
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request, HttpServletRequest servletRequest) {
        RefreshToken refreshTokenEntity = refreshTokenService.validateAndGetToken(request.getRefreshToken());
        User user = refreshTokenEntity.getUser();

        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountStatusException("Account is currently " + user.getStatus() + ". Token refresh restricted.");
        }

        // Revoke old refresh token & issue new one (Rotation)
        refreshTokenService.revokeRefreshToken(request.getRefreshToken());
        String newRefreshToken = refreshTokenService.createRefreshToken(user);

        String newAccessToken = tokenProvider.generateToken(user.getId(), user.getEmail(), user.getRole());

        auditLogService.logEvent(
                user.getId(),
                AuditEventType.TOKEN_REFRESHED,
                "Access token successfully refreshed",
                servletRequest
        );

        return AuthResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getExpirationMs())
                .user(userService.toSafeUserDto(user))
                .build();
    }

    @Transactional
    public void logout(RefreshTokenRequest request, HttpServletRequest servletRequest) {
        if (request != null && request.getRefreshToken() != null) {
            refreshTokenService.revokeRefreshToken(request.getRefreshToken());
        }

        auditLogService.logEvent(
                null,
                AuditEventType.LOGOUT,
                "User logged out",
                servletRequest
        );
    }

    @Transactional
    public void changePassword(UUID userId, ChangePasswordRequest request, HttpServletRequest servletRequest) {
        User user = userService.getUserEntityById(userId);

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Current password is incorrect");
        }

        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new PasswordPolicyException("New password and confirm new password do not match");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoke all refresh tokens on password change
        refreshTokenService.revokeAllUserRefreshTokens(user);

        auditLogService.logEvent(
                user.getId(),
                AuditEventType.PASSWORD_CHANGED,
                "Password changed successfully. All active sessions invalidated.",
                servletRequest
        );
    }

    @Transactional
    public String forgotPassword(ForgotPasswordRequest request, HttpServletRequest servletRequest) {
        String normalizedEmail = request.getEmail().toLowerCase().trim();
        Optional<User> userOptional = userRepository.findByEmail(normalizedEmail);

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (user.getStatus() == AccountStatus.ACTIVE) {
                String rawToken = passwordResetService.createResetToken(user);
                auditLogService.logEvent(
                        user.getId(),
                        AuditEventType.PASSWORD_RESET_REQUESTED,
                        "Password reset requested",
                        servletRequest
                );
                log.info("Generated reset token for email {}: {}", normalizedEmail, rawToken);
            }
        } else {
            auditLogService.logEvent(
                    null,
                    AuditEventType.PASSWORD_RESET_REQUESTED,
                    "Password reset requested for non-existent email: " + normalizedEmail,
                    servletRequest
            );
        }

        return "If an account exists for this email, password reset instructions will be sent.";
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request, HttpServletRequest servletRequest) {
        if (!request.getNewPassword().equals(request.getConfirmNewPassword())) {
            throw new PasswordPolicyException("New password and confirm new password do not match");
        }

        User user = passwordResetService.validateAndUseToken(request.getToken());

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.resetFailedLoginAttempts();
        userRepository.save(user);

        refreshTokenService.revokeAllUserRefreshTokens(user);

        auditLogService.logEvent(
                user.getId(),
                AuditEventType.PASSWORD_RESET_COMPLETED,
                "Password reset completed successfully using token",
                servletRequest
        );
    }
}
