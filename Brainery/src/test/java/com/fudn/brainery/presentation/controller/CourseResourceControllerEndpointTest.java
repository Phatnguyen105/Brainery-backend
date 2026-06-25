package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CourseResourceControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCourseResourceApis() {
        assertEndpointMappings(CourseResourceController.class,
                endpoint("POST", "/api/instructor/courses/{courseId}/resources"),
                endpoint("POST", "/api/instructor/lessons/{lessonId}/resources"),
                endpoint("PUT", "/api/instructor/resources/{resourceId}"),
                endpoint("DELETE", "/api/instructor/resources/{resourceId}")
        );
    }
}
