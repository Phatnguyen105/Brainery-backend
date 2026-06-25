package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class PaymentControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedPaymentApis() {
        assertEndpointMappings(PaymentController.class,
                endpoint("POST", "/api/payments/webhook/{provider}"),
                endpoint("POST", "/api/me/payments/{orderId}/transactions"),
                endpoint("GET", "/api/me/transactions"),
                endpoint("GET", "/api/admin/transactions")
        );
    }
}
