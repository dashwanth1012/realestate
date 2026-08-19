package com.realestate.duediligence.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class ResendVerificationRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Valid email address is required")
    private String email;

    public ResendVerificationRequest() {
    }

    public ResendVerificationRequest(String email) {
        this.email = email;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public static ResendVerificationRequestBuilder builder() { return new ResendVerificationRequestBuilder(); }

    public static class ResendVerificationRequestBuilder {
        private String email;

        public ResendVerificationRequestBuilder email(String email) { this.email = email; return this; }

        public ResendVerificationRequest build() {
            return new ResendVerificationRequest(email);
        }
    }
}
