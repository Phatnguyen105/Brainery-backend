package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Request for coupon management and validation.
 */
public record CouponRequest(
        @NotBlank(message = "{validation.coupon_code_required}") String code,
        String discountType,
        BigDecimal discountValue,
        LocalDateTime startAt,
        LocalDateTime endAt,
        List<UUID> courseIds,
        UUID cartId
) {
}
