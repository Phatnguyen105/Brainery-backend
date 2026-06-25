package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class AdminCourseControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedAdminCourseApis() {
        assertEndpointMappings(AdminCourseController.class,
                endpoint("GET", "/api/admin/courses"),
                endpoint("POST", "/api/admin/courses"),
                endpoint("PUT", "/api/admin/courses/{courseId}"),
                endpoint("DELETE", "/api/admin/courses/{courseId}"),
                endpoint("PATCH", "/api/admin/courses/{courseId}/publish"),
                endpoint("PATCH", "/api/admin/courses/{courseId}/archive")
        );
    }
}
