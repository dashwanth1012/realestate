package com.realestate.duediligence.user.controller;

import com.realestate.duediligence.user.dto.AdminUserResponse;
import com.realestate.duediligence.user.dto.UpdateUserRoleRequest;
import com.realestate.duediligence.user.dto.UpdateUserStatusRequest;
import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;
import com.realestate.duediligence.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMINISTRATOR')")
@Tag(name = "Admin User Management", description = "Endpoints restricted to System Administrators for user lifecycle and role governance")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    @Operation(summary = "Search & list users", description = "Paginated listing with search filtering by email/name, status, and role.")
    public ResponseEntity<Page<AdminUserResponse>> getUsers(
            @RequestParam(required = false) Role role,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir
    ) {
        Sort sort = sortDir.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<AdminUserResponse> users = userService.searchUsers(role, status, search, pageable);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user details by ID", description = "Retrieves full user administration record by user ID.")
    public ResponseEntity<AdminUserResponse> getUserById(@PathVariable UUID id) {
        AdminUserResponse user = userService.getAdminUserResponseById(id);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update user account status", description = "Modifies account status (e.g. ACTIVE, SUSPENDED, LOCKED, INACTIVE).")
    public ResponseEntity<AdminUserResponse> updateUserStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserStatusRequest request,
            HttpServletRequest servletRequest
    ) {
        AdminUserResponse updatedUser = userService.updateUserStatus(id, request.getStatus(), servletRequest);
        return ResponseEntity.ok(updatedUser);
    }

    @PatchMapping("/{id}/role")
    @Operation(summary = "Update user role", description = "Assigns a new role to the user (e.g. ADMINISTRATOR, LEGAL_REVIEWER).")
    public ResponseEntity<AdminUserResponse> updateUserRole(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRoleRequest request,
            HttpServletRequest servletRequest
    ) {
        AdminUserResponse updatedUser = userService.updateUserRole(id, request.getRole(), servletRequest);
        return ResponseEntity.ok(updatedUser);
    }
}
