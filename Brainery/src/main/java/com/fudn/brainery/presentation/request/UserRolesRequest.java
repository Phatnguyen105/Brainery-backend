package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotNull;
import java.util.Set;

/**
 * Request for replacing a user's roles.
 */
public record UserRolesRequest(
        @NotNull(message = "{validation.roles_required}") Set<String> roles
) {
}
