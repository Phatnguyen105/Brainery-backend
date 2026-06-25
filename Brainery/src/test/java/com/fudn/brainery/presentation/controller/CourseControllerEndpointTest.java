package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CourseControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCourseCatalogApis() {
        assertEndpointMappings(CourseController.class,
                endpoint("GET", "/api/courses"),
                endpoint("GET", "/api/courses/{courseId}"),
                endpoint("GET", "/api/courses/featured"),
                endpoint("GET", "/api/courses/{courseId}/sections"),
                endpoint("GET", "/api/categories"),
                endpoint("GET", "/api/tags")
        );
    }
}
