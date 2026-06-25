package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class InstructorCourseControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedInstructorCourseApis() {
        assertEndpointMappings(InstructorCourseController.class,
                endpoint("GET", "/api/instructor/courses"),
                endpoint("POST", "/api/instructor/courses"),
                endpoint("PUT", "/api/instructor/courses/{courseId}"),
                endpoint("DELETE", "/api/instructor/courses/{courseId}")
        );
    }
}
