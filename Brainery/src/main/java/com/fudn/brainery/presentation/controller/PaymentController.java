package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.PaymentService;
import com.fudn.brainery.presentation.request.TransactionRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import com.fudn.brainery.presentation.response.TransactionResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Payment transaction and webhook APIs.
 */
@RestController
@RequestMapping("/api")
public class PaymentController extends BaseController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/me/payments/{orderId}/transactions")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<TransactionResponse>> createTransaction(Principal principal, @PathVariable UUID orderId, @Valid @RequestBody TransactionRequest request) {
        return created(paymentService.createTransaction(principal.getName(), orderId, request));
    }

    @PostMapping("/payments/webhook/{provider}")
    public ResponseEntity<ApiResponse<TransactionResponse>> webhook(@PathVariable String provider, @RequestBody String payload) {
        return ok(paymentService.handlePaymentWebhook(provider, payload));
    }

    @GetMapping("/me/transactions")
    @PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> myTransactions(Principal principal, Pageable pageable) {
        return ok(PageResponse.from(paymentService.findMyTransactions(principal.getName(), pageable)));
    }

    @GetMapping("/admin/transactions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<TransactionResponse>>> adminTransactions(Pageable pageable) {
        return ok(PageResponse.from(paymentService.findAdminTransactions(pageable)));
    }
}
