package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class AdminUserControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedAdminUserApis() {
        assertEndpointMappings(AdminUserController.class,
                endpoint("GET", "/api/admin/users"),
                endpoint("GET", "/api/admin/users/{userId}"),
                endpoint("PATCH", "/api/admin/users/{userId}/status"),
                endpoint("PATCH", "/api/admin/users/{userId}/roles"),
                endpoint("DELETE", "/api/admin/users/{userId}")
        );
    }
}
