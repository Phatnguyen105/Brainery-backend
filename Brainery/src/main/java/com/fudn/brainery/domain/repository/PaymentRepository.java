package com.fudn.brainery.domain.repository;

import com.fudn.brainery.presentation.request.TransactionRequest;
import com.fudn.brainery.presentation.response.TransactionResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentRepository {
    TransactionResponse createTransaction(String userEmail, UUID orderId, TransactionRequest request);

    TransactionResponse handlePaymentWebhook(String provider, String payload);

    Page<TransactionResponse> findMyTransactions(String userEmail, Pageable pageable);

    Page<TransactionResponse> findAdminTransactions(Pageable pageable);
}
