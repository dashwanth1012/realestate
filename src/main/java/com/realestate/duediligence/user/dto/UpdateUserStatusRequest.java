package com.realestate.duediligence.user.dto;

import com.realestate.duediligence.user.entity.AccountStatus;
import jakarta.validation.constraints.NotNull;

public class UpdateUserStatusRequest {

    @NotNull(message = "Account status is required")
    private AccountStatus status;

    public UpdateUserStatusRequest() {
    }

    public UpdateUserStatusRequest(AccountStatus status) {
        this.status = status;
    }

    public AccountStatus getStatus() { return status; }
    public void setStatus(AccountStatus status) { this.status = status; }

    public static UpdateUserStatusRequestBuilder builder() { return new UpdateUserStatusRequestBuilder(); }

    public static class UpdateUserStatusRequestBuilder {
        private AccountStatus status;

        public UpdateUserStatusRequestBuilder status(AccountStatus status) { this.status = status; return this; }

        public UpdateUserStatusRequest build() {
            return new UpdateUserStatusRequest(status);
        }
    }
}
