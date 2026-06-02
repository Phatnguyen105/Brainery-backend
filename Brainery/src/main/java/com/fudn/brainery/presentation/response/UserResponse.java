package com.fudn.brainery.presentation.response;

import java.time.Instant;
import java.util.List;

public class UserResponse {

    private final String userId;
    private final String fullName;
    private final String email;
    private final String phoneNumber;
    private final String status;
    private final List<String> roles;
    private final Instant createdAt;

    public UserResponse(
            String userId,
            String fullName,
            String email,
            String phoneNumber,
            String status,
            List<String> roles,
            Instant createdAt
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.status = status;
        this.roles = roles;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getStatus() {
        return status;
    }

    public List<String> getRoles() {
        return roles;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
