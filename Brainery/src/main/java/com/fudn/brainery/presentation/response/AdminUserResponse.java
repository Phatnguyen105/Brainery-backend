package com.fudn.brainery.presentation.response;

import java.util.Set;
import java.util.UUID;

/**
 * Response for admin user management.
 */
public record AdminUserResponse(UUID id, String fullName, String email, String status, Set<String> roles) {
    public static AdminUserResponse empty(UUID id) {
        return new AdminUserResponse(id, null, null, null, Set.of());
    }

    public static AdminUserResponse status(UUID id, String status) {
        return new AdminUserResponse(id, null, null, status, Set.of());
    }

    public static AdminUserResponse roles(UUID id, Set<String> roles) {
        return new AdminUserResponse(id, null, null, null, roles);
    }
}
