package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Request for creating a payment transaction.
 */
public record TransactionRequest(
        @NotBlank(message = "{validation.provider_required}") String provider,
        String paymentProviderId,
        @NotNull(message = "{validation.amount_required}") BigDecimal amount,
        String storePlatform,
        String storeReceipt,
        String purchaseToken
) {
}
