package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request for updating editable course metadata.
 */
public record CourseUpdateRequest(
        UUID categoryId,
        UUID instructorId,
        String title,
        String slug,
        String description,
        String level,
        @DecimalMin(value = "0.0", message = "{validation.price_invalid}") BigDecimal price,
        String courseImageUrl,
        String previewVideoUrl,
        String status,
        Boolean isFeatured
) {
}
