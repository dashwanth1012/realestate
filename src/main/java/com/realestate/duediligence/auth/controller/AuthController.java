package com.realestate.duediligence.auth.controller;

import com.realestate.duediligence.auth.dto.*;
import com.realestate.duediligence.auth.service.AuthService;
import com.realestate.duediligence.common.util.SecurityUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Endpoints for User Onboarding, Authentication, Token Refresh, Email Verification, and Password Management")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Creates a new user account in PENDING_VERIFICATION state. Self-registration as ADMINISTRATOR is forbidden.")
    public ResponseEntity<SafeUserDto> register(
            @Valid @RequestBody RegisterRequest request,
            HttpServletRequest servletRequest
    ) {
        SafeUserDto registeredUser = authService.register(request, servletRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(registeredUser);
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Verify user email", description = "Validates verification token and activates the account.")
    public ResponseEntity<SafeUserDto> verifyEmail(
            @Valid @RequestBody VerifyEmailRequest request,
            HttpServletRequest servletRequest
    ) {
        SafeUserDto verifiedUser = authService.verifyEmail(request, servletRequest);
        return ResponseEntity.ok(verifiedUser);
    }

    @PostMapping("/resend-verification")
    @Operation(summary = "Resend verification token", description = "Generates a new verification link for pending accounts. Protected against account enumeration.")
    public ResponseEntity<Map<String, String>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest request,
            HttpServletRequest servletRequest
    ) {
        String message = authService.resendVerification(request, servletRequest);
        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Validates credentials, checks account status/lockouts, and issues Access JWT and Refresh Token.")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest
    ) {
        AuthResponse response = authService.login(request, servletRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh access token", description = "Validates refresh token, rotates tokens, and issues new Access JWT.")
    public ResponseEntity<AuthResponse> refreshToken(
            @Valid @RequestBody RefreshTokenRequest request,
            HttpServletRequest servletRequest
    ) {
        AuthResponse response = authService.refreshToken(request, servletRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout user", description = "Revokes refresh token and terminates session.")
    public ResponseEntity<Map<String, String>> logout(
            @RequestBody(required = false) RefreshTokenRequest request,
            HttpServletRequest servletRequest
    ) {
        authService.logout(request, servletRequest);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @PostMapping("/change-password")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Change current password", description = "Updates password for authenticated user and invalidates all active sessions.")
    public ResponseEntity<Map<String, String>> changePassword(
            @Valid @RequestBody ChangePasswordRequest request,
            HttpServletRequest servletRequest
    ) {
        UUID userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("Authenticated user required"));
        
        authService.changePassword(userId, request, servletRequest);
        return ResponseEntity.ok(Map.of("message", "Password changed successfully"));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Request password reset", description = "Generates a reset token. Protects against account enumeration.")
    public ResponseEntity<Map<String, String>> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request,
            HttpServletRequest servletRequest
    ) {
        String message = authService.forgotPassword(request, servletRequest);
        return ResponseEntity.ok(Map.of("message", message));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Reset password using token", description = "Resets password using a single-use valid reset token.")
    public ResponseEntity<Map<String, String>> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request,
            HttpServletRequest servletRequest
    ) {
        authService.resetPassword(request, servletRequest);
        return ResponseEntity.ok(Map.of("message", "Password reset successfully. You may now log in with your new password."));
    }
}
