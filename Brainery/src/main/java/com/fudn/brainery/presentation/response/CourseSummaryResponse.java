package com.fudn.brainery.presentation.response;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Public course card response for lists, search results, wishlist, and enrollments.
 */
public record CourseSummaryResponse(
        UUID id,
        String title,
        String slug,
        String level,
        BigDecimal price,
        String courseImageUrl,
        String instructorName,
        BigDecimal averageRating,
        Long totalReviews,
        Boolean isFeatured
) {
}
