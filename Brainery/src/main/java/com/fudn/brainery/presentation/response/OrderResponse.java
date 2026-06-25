package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.CheckoutRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for checkout and order history.
 */
public record OrderResponse(UUID id, String userEmail, String status, BigDecimal totalAmount, BigDecimal discountAmount, BigDecimal finalPrice, LocalDateTime createdAt) {
    public static OrderResponse created(UUID id, String userEmail, CheckoutRequest request) {
        return new OrderResponse(id, userEmail, "PENDING", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, LocalDateTime.now());
    }

    public static OrderResponse empty(UUID id) {
        return new OrderResponse(id, null, null, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, null);
    }

    public static OrderResponse paid(UUID id) {
        return new OrderResponse(id, null, "PAID", BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, LocalDateTime.now());
    }
}
