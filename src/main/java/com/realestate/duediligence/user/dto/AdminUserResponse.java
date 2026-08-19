package com.realestate.duediligence.user.dto;

import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;

import java.time.Instant;
import java.util.UUID;

public class AdminUserResponse {

    private UUID id;
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNumber;
    private Role role;
    private String organizationName;
    private AccountStatus status;
    private boolean emailVerified;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant lastLoginAt;

    public AdminUserResponse() {
    }

    public AdminUserResponse(UUID id, String firstName, String lastName, String email, String phoneNumber, Role role, String organizationName, AccountStatus status, boolean emailVerified, Instant createdAt, Instant updatedAt, Instant lastLoginAt) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.role = role;
        this.organizationName = organizationName;
        this.status = status;
        this.emailVerified = emailVerified;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastLoginAt = lastLoginAt;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }

    public Instant getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public static AdminUserResponseBuilder builder() { return new AdminUserResponseBuilder(); }

    public static class AdminUserResponseBuilder {
        private UUID id;
        private String firstName;
        private String lastName;
        private String email;
        private String phoneNumber;
        private Role role;
        private String organizationName;
        private AccountStatus status;
        private boolean emailVerified;
        private Instant createdAt;
        private Instant updatedAt;
        private Instant lastLoginAt;

        public AdminUserResponseBuilder id(UUID id) { this.id = id; return this; }
        public AdminUserResponseBuilder firstName(String firstName) { this.firstName = firstName; return this; }
        public AdminUserResponseBuilder lastName(String lastName) { this.lastName = lastName; return this; }
        public AdminUserResponseBuilder email(String email) { this.email = email; return this; }
        public AdminUserResponseBuilder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public AdminUserResponseBuilder role(Role role) { this.role = role; return this; }
        public AdminUserResponseBuilder organizationName(String organizationName) { this.organizationName = organizationName; return this; }
        public AdminUserResponseBuilder status(AccountStatus status) { this.status = status; return this; }
        public AdminUserResponseBuilder emailVerified(boolean emailVerified) { this.emailVerified = emailVerified; return this; }
        public AdminUserResponseBuilder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public AdminUserResponseBuilder updatedAt(Instant updatedAt) { this.updatedAt = updatedAt; return this; }
        public AdminUserResponseBuilder lastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; return this; }

        public AdminUserResponse build() {
            return new AdminUserResponse(id, firstName, lastName, email, phoneNumber, role, organizationName, status, emailVerified, createdAt, updatedAt, lastLoginAt);
        }
    }
}
