package com.realestate.duediligence.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ChangePasswordRequest {

    @NotBlank(message = "Current password is required")
    private String currentPassword;

    @NotBlank(message = "New password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^+=!_])[A-Za-z\\d@$!%*?&#^+=!_]{8,}$",
        message = "New password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character"
    )
    private String newPassword;

    @NotBlank(message = "Confirm new password is required")
    private String confirmNewPassword;

    public ChangePasswordRequest() {
    }

    public ChangePasswordRequest(String currentPassword, String newPassword, String confirmNewPassword) {
        this.currentPassword = currentPassword;
        this.newPassword = newPassword;
        this.confirmNewPassword = confirmNewPassword;
    }

    public String getCurrentPassword() { return currentPassword; }
    public void setCurrentPassword(String currentPassword) { this.currentPassword = currentPassword; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

    public String getConfirmNewPassword() { return confirmNewPassword; }
    public void setConfirmNewPassword(String confirmNewPassword) { this.confirmNewPassword = confirmNewPassword; }

    public static ChangePasswordRequestBuilder builder() { return new ChangePasswordRequestBuilder(); }

    public static class ChangePasswordRequestBuilder {
        private String currentPassword;
        private String newPassword;
        private String confirmNewPassword;

        public ChangePasswordRequestBuilder currentPassword(String currentPassword) { this.currentPassword = currentPassword; return this; }
        public ChangePasswordRequestBuilder newPassword(String newPassword) { this.newPassword = newPassword; return this; }
        public ChangePasswordRequestBuilder confirmNewPassword(String confirmNewPassword) { this.confirmNewPassword = confirmNewPassword; return this; }

        public ChangePasswordRequest build() {
            return new ChangePasswordRequest(currentPassword, newPassword, confirmNewPassword);
        }
    }
}
