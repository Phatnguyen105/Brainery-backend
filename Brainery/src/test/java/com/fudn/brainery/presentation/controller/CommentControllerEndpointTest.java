package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class CommentControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedCommentApis() {
        assertEndpointMappings(CommentController.class,
                endpoint("POST", "/api/lessons/{lessonId}/comments"),
                endpoint("PUT", "/api/comments/{commentId}"),
                endpoint("DELETE", "/api/comments/{commentId}"),
                endpoint("PATCH", "/api/instructor/comments/{commentId}/pin")
        );
    }
}
