package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class OrderControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedOrderApis() {
        assertEndpointMappings(OrderController.class,
                endpoint("POST", "/api/me/orders/checkout"),
                endpoint("GET", "/api/me/orders"),
                endpoint("GET", "/api/me/orders/{orderId}"),
                endpoint("PATCH", "/api/admin/orders/{orderId}/mark-paid")
        );
    }
}
