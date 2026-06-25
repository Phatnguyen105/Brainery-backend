package com.fudn.brainery.presentation.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response for the current user's shopping cart.
 */
public record CartResponse(UUID id, List<CourseSummaryResponse> items, BigDecimal totalAmount) {
    public static CartResponse empty() {
        return new CartResponse(null, List.of(), BigDecimal.ZERO);
    }
}
