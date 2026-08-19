package com.realestate.duediligence.auth.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ResetPasswordRequest {

    @NotBlank(message = "Token is required")
    private String token;

    @NotBlank(message = "New password is required")
    @Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&#^+=!_])[A-Za-z\\d@$!%*?&#^+=!_]{8,}$",
        message = "New password must be at least 8 characters long and contain at least one uppercase letter, one lowercase letter, one number, and one special character"
    )
    private String newPassword;

    @NotBlank(message = "Confirm new password is required")
    private String confirmNewPassword;

    public ResetPasswordRequest() {
    }

    public ResetPasswordRequest(String token, String newPassword, String confirmNewPassword) {
        this.token = token;
        this.newPassword = newPassword;
        this.confirmNewPassword = confirmNewPassword;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public String getNewPassword() { return newPassword; }
    public void setNewPassword(String newPassword) { this.newPassword = newPassword; }

    public String getConfirmNewPassword() { return confirmNewPassword; }
    public void setConfirmNewPassword(String confirmNewPassword) { this.confirmNewPassword = confirmNewPassword; }

    public static ResetPasswordRequestBuilder builder() { return new ResetPasswordRequestBuilder(); }

    public static class ResetPasswordRequestBuilder {
        private String token;
        private String newPassword;
        private String confirmNewPassword;

        public ResetPasswordRequestBuilder token(String token) { this.token = token; return this; }
        public ResetPasswordRequestBuilder newPassword(String newPassword) { this.newPassword = newPassword; return this; }
        public ResetPasswordRequestBuilder confirmNewPassword(String confirmNewPassword) { this.confirmNewPassword = confirmNewPassword; return this; }

        public ResetPasswordRequest build() {
            return new ResetPasswordRequest(token, newPassword, confirmNewPassword);
        }
    }
}
