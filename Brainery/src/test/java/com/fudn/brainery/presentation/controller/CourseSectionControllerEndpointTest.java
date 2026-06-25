package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CourseSectionControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCourseSectionApis() {
        assertEndpointMappings(CourseSectionController.class,
                endpoint("POST", "/api/instructor/courses/{courseId}/sections"),
                endpoint("PUT", "/api/instructor/sections/{sectionId}"),
                endpoint("DELETE", "/api/instructor/sections/{sectionId}"),
                endpoint("PATCH", "/api/instructor/courses/{courseId}/sections/reorder")
        );
    }
}
