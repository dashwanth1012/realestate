package com.realestate.duediligence.auth.dto;

import com.realestate.duediligence.user.entity.AccountStatus;
import com.realestate.duediligence.user.entity.Role;

import java.time.Instant;
import java.util.UUID;

public class SafeUserDto {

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
    private Instant lastLoginAt;

    public SafeUserDto() {
    }

    public SafeUserDto(UUID id, String firstName, String lastName, String email, String phoneNumber, Role role, String organizationName, AccountStatus status, boolean emailVerified, Instant createdAt, Instant lastLoginAt) {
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

    public Instant getLastLoginAt() { return lastLoginAt; }
    public void setLastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; }

    public static SafeUserDtoBuilder builder() { return new SafeUserDtoBuilder(); }

    public static class SafeUserDtoBuilder {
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
        private Instant lastLoginAt;

        public SafeUserDtoBuilder id(UUID id) { this.id = id; return this; }
        public SafeUserDtoBuilder firstName(String firstName) { this.firstName = firstName; return this; }
        public SafeUserDtoBuilder lastName(String lastName) { this.lastName = lastName; return this; }
        public SafeUserDtoBuilder email(String email) { this.email = email; return this; }
        public SafeUserDtoBuilder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public SafeUserDtoBuilder role(Role role) { this.role = role; return this; }
        public SafeUserDtoBuilder organizationName(String organizationName) { this.organizationName = organizationName; return this; }
        public SafeUserDtoBuilder status(AccountStatus status) { this.status = status; return this; }
        public SafeUserDtoBuilder emailVerified(boolean emailVerified) { this.emailVerified = emailVerified; return this; }
        public SafeUserDtoBuilder createdAt(Instant createdAt) { this.createdAt = createdAt; return this; }
        public SafeUserDtoBuilder lastLoginAt(Instant lastLoginAt) { this.lastLoginAt = lastLoginAt; return this; }

        public SafeUserDto build() {
            return new SafeUserDto(id, firstName, lastName, email, phoneNumber, role, organizationName, status, emailVerified, createdAt, lastLoginAt);
        }
    }
}
