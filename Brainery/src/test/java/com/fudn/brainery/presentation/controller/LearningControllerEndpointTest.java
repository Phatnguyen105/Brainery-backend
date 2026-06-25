package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class LearningControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedLearningApis() {
        assertEndpointMappings(LearningController.class,
                endpoint("GET", "/api/me/enrollments"),
                endpoint("GET", "/api/me/enrollments/{courseId}"),
                endpoint("POST", "/api/me/lessons/{lessonId}/progress"),
                endpoint("GET", "/api/me/courses/{courseId}/progress"),
                endpoint("POST", "/api/me/lessons/{lessonId}/complete")
        );
    }
}
