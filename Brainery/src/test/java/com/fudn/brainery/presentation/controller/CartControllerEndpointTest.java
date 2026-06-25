package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CartControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCartApis() {
        assertEndpointMappings(CartController.class,
                endpoint("GET", "/api/me/cart"),
                endpoint("POST", "/api/me/cart/items/{courseId}"),
                endpoint("DELETE", "/api/me/cart/items/{courseId}"),
                endpoint("DELETE", "/api/me/cart")
        );
    }
}
