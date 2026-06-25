package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request for admin user status changes.
 */
public record UserStatusRequest(
        @NotBlank(message = "{validation.status_required}") String status
) {
}
