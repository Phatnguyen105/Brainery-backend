package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.CouponRequest;
import java.math.BigDecimal;
import java.util.UUID;

/**
 * Response for coupon management and validation.
 */
public record CouponResponse(UUID id, String code, String discountType, BigDecimal discountValue, Boolean active, Boolean valid) {
    public static CouponResponse fromRequest(UUID id, CouponRequest request, boolean valid) {
        return new CouponResponse(id, request.code(), request.discountType(), request.discountValue(), true, valid);
    }

    public static CouponResponse basic(UUID id, boolean active) {
        return new CouponResponse(id, null, null, null, active, active);
    }
}
