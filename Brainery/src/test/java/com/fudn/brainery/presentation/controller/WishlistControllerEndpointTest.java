package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class WishlistControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedWishlistApis() {
        assertEndpointMappings(WishlistController.class,
                endpoint("GET", "/api/me/wishlist"),
                endpoint("POST", "/api/me/wishlist/{courseId}"),
                endpoint("DELETE", "/api/me/wishlist/{courseId}")
        );
    }
}
