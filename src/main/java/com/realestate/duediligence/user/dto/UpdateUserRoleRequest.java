package com.realestate.duediligence.user.dto;

import com.realestate.duediligence.user.entity.Role;
import jakarta.validation.constraints.NotNull;

public class UpdateUserRoleRequest {

    @NotNull(message = "Role is required")
    private Role role;

    public UpdateUserRoleRequest() {
    }

    public UpdateUserRoleRequest(Role role) {
        this.role = role;
    }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public static UpdateUserRoleRequestBuilder builder() { return new UpdateUserRoleRequestBuilder(); }

    public static class UpdateUserRoleRequestBuilder {
        private Role role;

        public UpdateUserRoleRequestBuilder role(Role role) { this.role = role; return this; }

        public UpdateUserRoleRequest build() {
            return new UpdateUserRoleRequest(role);
        }
    }
}
