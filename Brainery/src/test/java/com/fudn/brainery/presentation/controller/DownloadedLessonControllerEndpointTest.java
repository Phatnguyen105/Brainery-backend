package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class DownloadedLessonControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedDownloadedLessonApis() {
        assertEndpointMappings(DownloadedLessonController.class,
                endpoint("GET", "/api/me/downloaded-lessons"),
                endpoint("POST", "/api/me/downloaded-lessons"),
                endpoint("PATCH", "/api/me/downloaded-lessons/{downloadId}/remove")
        );
    }
}
