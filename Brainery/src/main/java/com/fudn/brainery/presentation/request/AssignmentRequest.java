package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

/**
 * Request for creating or updating assignments.
 */
public record AssignmentRequest(
        @NotBlank(message = "{validation.title_required}") String title,
        String description,
        LocalDateTime dueAt,
        Integer maxScore
) {
}
