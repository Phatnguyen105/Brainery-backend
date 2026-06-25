package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request for creating or updating a course section.
 */
public record SectionRequest(
        @NotBlank(message = "{validation.title_required}") String title,
        Integer sortOrder
) {
}
