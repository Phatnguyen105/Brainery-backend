package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Request for reviewing an enrolled course.
 */
public record ReviewRequest(
        @NotNull(message = "{validation.rating_required}") @Min(1) @Max(5) Integer rating,
        String content
) {
}
