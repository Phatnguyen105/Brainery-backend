package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class AssignmentControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedAssignmentApis() {
        assertEndpointMappings(AssignmentController.class,
                endpoint("GET", "/api/lessons/{lessonId}/assignments"),
                endpoint("POST", "/api/me/assignments/{assignmentId}/submissions"),
                endpoint("POST", "/api/instructor/lessons/{lessonId}/assignments"),
                endpoint("PUT", "/api/instructor/assignments/{assignmentId}"),
                endpoint("DELETE", "/api/instructor/assignments/{assignmentId}"),
                endpoint("GET", "/api/instructor/assignments/{assignmentId}/submissions"),
                endpoint("PATCH", "/api/instructor/submissions/{submissionId}/grade")
        );
    }
}
