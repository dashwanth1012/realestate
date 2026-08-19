package com.realestate.duediligence.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UpdateProfileRequest {

    @NotBlank(message = "First name is required")
    @Size(max = 100, message = "First name cannot exceed 100 characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(max = 100, message = "Last name cannot exceed 100 characters")
    private String lastName;

    @Pattern(
        regexp = "^$|^\\+?[1-9]\\d{1,14}$|^\\(?\\d{3}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{4}$",
        message = "Invalid phone number format"
    )
    private String phoneNumber;

    @Size(max = 200, message = "Organization name cannot exceed 200 characters")
    private String organizationName;

    public UpdateProfileRequest() {
    }

    public UpdateProfileRequest(String firstName, String lastName, String phoneNumber, String organizationName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
        this.organizationName = organizationName;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) { this.organizationName = organizationName; }

    public static UpdateProfileRequestBuilder builder() { return new UpdateProfileRequestBuilder(); }

    public static class UpdateProfileRequestBuilder {
        private String firstName;
        private String lastName;
        private String phoneNumber;
        private String organizationName;

        public UpdateProfileRequestBuilder firstName(String firstName) { this.firstName = firstName; return this; }
        public UpdateProfileRequestBuilder lastName(String lastName) { this.lastName = lastName; return this; }
        public UpdateProfileRequestBuilder phoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; return this; }
        public UpdateProfileRequestBuilder organizationName(String organizationName) { this.organizationName = organizationName; return this; }

        public UpdateProfileRequest build() {
            return new UpdateProfileRequest(firstName, lastName, phoneNumber, organizationName);
        }
    }
}
