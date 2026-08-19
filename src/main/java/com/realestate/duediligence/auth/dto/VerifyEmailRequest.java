package com.realestate.duediligence.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class VerifyEmailRequest {

    @NotBlank(message = "Verification token is required")
    private String token;

    public VerifyEmailRequest() {
    }

    public VerifyEmailRequest(String token) {
        this.token = token;
    }

    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }

    public static VerifyEmailRequestBuilder builder() { return new VerifyEmailRequestBuilder(); }

    public static class VerifyEmailRequestBuilder {
        private String token;

        public VerifyEmailRequestBuilder token(String token) { this.token = token; return this; }

        public VerifyEmailRequest build() {
            return new VerifyEmailRequest(token);
        }
    }
}
