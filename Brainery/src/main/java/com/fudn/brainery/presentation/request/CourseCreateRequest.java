package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Request for creating a course by admin or instructor.
 */
public record CourseCreateRequest(
        @NotNull(message = "{validation.category_id_required}") UUID categoryId,
        UUID instructorId,
        @NotBlank(message = "{validation.title_required}") String title,
        @NotBlank(message = "{validation.slug_required}") String slug,
        String description,
        String level,
        @DecimalMin(value = "0.0", message = "{validation.price_invalid}") BigDecimal price,
        String courseImageUrl,
        String previewVideoUrl,
        String status,
        Boolean isFeatured
) {
}
