package com.realestate.duediligence.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class ForgotPasswordRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email address is required")
    private String email;

    public ForgotPasswordRequest() {
    }

    public ForgotPasswordRequest(String email) {
        this.email = email;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public static ForgotPasswordRequestBuilder builder() { return new ForgotPasswordRequestBuilder(); }

    public static class ForgotPasswordRequestBuilder {
        private String email;

        public ForgotPasswordRequestBuilder email(String email) { this.email = email; return this; }

        public ForgotPasswordRequest build() {
            return new ForgotPasswordRequest(email);
        }
    }
}
