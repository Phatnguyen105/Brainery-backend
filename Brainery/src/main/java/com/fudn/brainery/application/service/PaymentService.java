package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.repository.PaymentRepository;
import com.fudn.brainery.presentation.request.TransactionRequest;
import com.fudn.brainery.presentation.response.TransactionResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {

    private final PaymentRepository repository;
    private final AuditLogService auditLogService;

    public PaymentService(PaymentRepository repository, AuditLogService auditLogService) {
        this.repository = repository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public TransactionResponse createTransaction(String userEmail, UUID orderId, TransactionRequest request) {
        TransactionResponse response = repository.createTransaction(userEmail, orderId, request);
        auditLogService.record(userEmail, null, "PAYMENT_TRANSACTION_CREATE", "Order", orderId.toString(), "User created payment transaction");
        return response;
    }

    @Transactional
    public TransactionResponse handlePaymentWebhook(String provider, String payload) {
        TransactionResponse response = repository.handlePaymentWebhook(provider, payload);
        String action = payload != null && payload.toLowerCase().contains("success") ? "PAYMENT_SUCCESS" : "PAYMENT_WEBHOOK_RECEIVED";
        if (payload != null && payload.toLowerCase().contains("fail")) {
            action = "PAYMENT_FAILED";
        }
        auditLogService.recordSystem(action, "Transaction", response.id() == null ? null : response.id().toString(), "Payment webhook received from " + provider);
        return response;
    }

    public Page<TransactionResponse> findMyTransactions(String userEmail, Pageable pageable) {
        return repository.findMyTransactions(userEmail, pageable);
    }

    public Page<TransactionResponse> findAdminTransactions(Pageable pageable) {
        return repository.findAdminTransactions(pageable);
    }
}