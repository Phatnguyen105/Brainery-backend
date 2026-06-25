package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CouponControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCouponApis() {
        assertEndpointMappings(CouponController.class,
                endpoint("GET", "/api/admin/coupons"),
                endpoint("POST", "/api/admin/coupons"),
                endpoint("PUT", "/api/admin/coupons/{couponId}"),
                endpoint("DELETE", "/api/admin/coupons/{couponId}"),
                endpoint("PATCH", "/api/admin/coupons/{couponId}/activate"),
                endpoint("PATCH", "/api/admin/coupons/{couponId}/deactivate")
        );
    }
}
