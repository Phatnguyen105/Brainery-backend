package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class AuditLogControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedAuditLogApis() {
        assertEndpointMappings(AuditLogController.class,
                endpoint("GET", "/api/admin/audit-logs")
        );
    }
}
