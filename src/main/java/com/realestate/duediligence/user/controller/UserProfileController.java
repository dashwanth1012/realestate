package com.realestate.duediligence.user.controller;

import com.realestate.duediligence.auth.dto.SafeUserDto;
import com.realestate.duediligence.common.util.SecurityUtils;
import com.realestate.duediligence.user.dto.UpdateProfileRequest;
import com.realestate.duediligence.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "User Profile", description = "Endpoints for managing current user profile")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get current authenticated user profile", description = "Returns details of the logged-in user.")
    public ResponseEntity<SafeUserDto> getCurrentUserProfile() {
        UUID userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("Authenticated user required"));
        
        SafeUserDto profile = userService.getUserProfile(userId);
        return ResponseEntity.ok(profile);
    }

    @PutMapping("/me")
    @Operation(summary = "Update profile", description = "Updates first name, last name, phone number, and organization name for logged-in user.")
    public ResponseEntity<SafeUserDto> updateProfile(
            @Valid @RequestBody UpdateProfileRequest request,
            HttpServletRequest servletRequest
    ) {
        UUID userId = SecurityUtils.getCurrentUserId()
                .orElseThrow(() -> new IllegalStateException("Authenticated user required"));

        SafeUserDto updatedProfile = userService.updateUserProfile(userId, request, servletRequest);
        return ResponseEntity.ok(updatedProfile);
    }
}
