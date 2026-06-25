package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class LessonControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedLessonApis() {
        assertEndpointMappings(LessonController.class,
                endpoint("POST", "/api/instructor/sections/{sectionId}/lessons"),
                endpoint("PUT", "/api/instructor/lessons/{lessonId}"),
                endpoint("DELETE", "/api/instructor/lessons/{lessonId}"),
                endpoint("PATCH", "/api/instructor/sections/{sectionId}/lessons/reorder")
        );
    }
}
