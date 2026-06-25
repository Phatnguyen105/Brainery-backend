package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class EnrollmentControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedEnrollmentApis() {
        assertEndpointMappings(EnrollmentController.class,
                endpoint("POST", "/api/enrollments")
        );
    }
}
