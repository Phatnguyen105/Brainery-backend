package com.fudn.brainery.presentation.request;

/**
 * Request for creating an order from the current cart.
 */
public record CheckoutRequest(
        String couponCode,
        String paymentMethod,
        String orderSource
) {
}
