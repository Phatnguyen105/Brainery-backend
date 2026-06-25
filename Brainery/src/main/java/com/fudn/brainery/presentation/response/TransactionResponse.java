package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.TransactionRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for payment transactions and webhook processing.
 */
public record TransactionResponse(
        UUID id,
        UUID orderId,
        String provider,
        BigDecimal amount,
        String status,
        LocalDateTime createdAt,
        String transactionCode,
        String checkoutUrl,
        String qrCode
) {
    public static TransactionResponse fromRequest(UUID id, UUID orderId, TransactionRequest request) {
        String code = "PAYOS-" + id.toString().substring(0, 8).toUpperCase();
        return new TransactionResponse(
                id,
                orderId,
                request.provider(),
                request.amount(),
                "Pending",
                LocalDateTime.now(),
                code,
                "https://sandbox.payos.vn/payment/" + code,
                "PAYOS|ORDER|" + orderId + "|AMOUNT|" + request.amount() + "|CODE|" + code
        );
    }

    public static TransactionResponse webhook(String provider) {
        return new TransactionResponse(UUID.randomUUID(), null, provider, BigDecimal.ZERO, "RECEIVED", LocalDateTime.now(), null, null, null);
    }
}
