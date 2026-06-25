package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CertificateControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCertificateApis() {
        assertEndpointMappings(CertificateController.class,
                endpoint("GET", "/api/certificates/verify/{verificationCode}"),
                endpoint("GET", "/api/me/certificates"),
                endpoint("POST", "/api/admin/enrollments/{enrollmentId}/certificates")
        );
    }
}
