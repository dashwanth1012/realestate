package com.realestate.duediligence.user.service;

import com.realestate.duediligence.audit.entity.AuditEventType;
import com.realestate.duediligence.audit.service.AuditLogService;
import com.realestate.duediligence.auth.dto.SafeUserDto;
import com.realestate.duediligence.exception.ResourceNotFoundException;
import com.realestate.duediligence.user.dto.AdminUserResponse;
import com.realestate.duediligence.user.dto.UpdateProfileRequest;
import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;
import com.realestate.duediligence.user.entity.User;
import com.realestate.duediligence.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, AuditLogService auditLogService) {
        this.userRepository = userRepository;
        this.auditLogService = auditLogService;
    }

    @Transactional(readOnly = true)
    public User getUserEntityById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public SafeUserDto getUserProfile(UUID userId) {
        User user = getUserEntityById(userId);
        return toSafeUserDto(user);
    }

    @Transactional
    public SafeUserDto updateUserProfile(UUID userId, UpdateProfileRequest request, HttpServletRequest servletRequest) {
        User user = getUserEntityById(userId);

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        if (request.getPhoneNumber() != null) {
            user.setPhoneNumber(request.getPhoneNumber().trim());
        }
        if (request.getOrganizationName() != null) {
            user.setOrganizationName(request.getOrganizationName().trim());
        }

        User updatedUser = userRepository.save(user);

        auditLogService.logEvent(
                updatedUser.getId(),
                AuditEventType.PROFILE_UPDATED,
                "User profile updated",
                servletRequest
        );

        return toSafeUserDto(updatedUser);
    }

    @Transactional(readOnly = true)
    public Page<AdminUserResponse> searchUsers(Role role, AccountStatus status, String search, Pageable pageable) {
        return userRepository.searchUsers(role, status, search, pageable)
                .map(this::toAdminUserResponse);
    }

    @Transactional(readOnly = true)
    public AdminUserResponse getAdminUserResponseById(UUID id) {
        User user = getUserEntityById(id);
        return toAdminUserResponse(user);
    }

    @Transactional
    public AdminUserResponse updateUserStatus(UUID id, AccountStatus newStatus, HttpServletRequest servletRequest) {
        User user = getUserEntityById(id);
        AccountStatus oldStatus = user.getStatus();
        
        if (oldStatus != newStatus) {
            user.setStatus(newStatus);
            user = userRepository.save(user);

            AuditEventType eventType = switch (newStatus) {
                case SUSPENDED -> AuditEventType.ACCOUNT_SUSPENDED;
                case ACTIVE -> AuditEventType.ACCOUNT_ACTIVATED;
                default -> AuditEventType.ACCOUNT_STATUS_CHANGED;
            };

            auditLogService.logEvent(
                    user.getId(),
                    eventType,
                    String.format("Account status changed from %s to %s", oldStatus, newStatus),
                    servletRequest
            );
        }

        return toAdminUserResponse(user);
    }

    @Transactional
    public AdminUserResponse updateUserRole(UUID id, Role newRole, HttpServletRequest servletRequest) {
        User user = getUserEntityById(id);
        Role oldRole = user.getRole();

        if (oldRole != newRole) {
            user.setRole(newRole);
            user = userRepository.save(user);

            auditLogService.logEvent(
                    user.getId(),
                    AuditEventType.ROLE_CHANGED,
                    String.format("Role changed from %s to %s", oldRole, newRole),
                    servletRequest
            );
        }

        return toAdminUserResponse(user);
    }

    public SafeUserDto toSafeUserDto(User user) {
        return SafeUserDto.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .organizationName(user.getOrganizationName())
                .status(user.getStatus())
                .emailVerified(user.isEmailVerified())
                .createdAt(user.getCreatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }

    public AdminUserResponse toAdminUserResponse(User user) {
        return AdminUserResponse.builder()
                .id(user.getId())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .email(user.getEmail())
                .phoneNumber(user.getPhoneNumber())
                .role(user.getRole())
                .organizationName(user.getOrganizationName())
                .status(user.getStatus())
                .emailVerified(user.isEmailVerified())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .lastLoginAt(user.getLastLoginAt())
                .build();
    }
}
