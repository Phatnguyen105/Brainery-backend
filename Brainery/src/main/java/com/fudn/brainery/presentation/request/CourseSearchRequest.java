package com.fudn.brainery.presentation.request;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Carries public/admin course search filters from query parameters.
 */
public record CourseSearchRequest(
        String keyword,
        UUID categoryId,
        UUID tagId,
        String level,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String status,
        UUID instructorId,
        String sort
) {
}
