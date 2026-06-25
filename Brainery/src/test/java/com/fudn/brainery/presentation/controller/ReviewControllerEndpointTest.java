package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class ReviewControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedReviewApis() {
        assertEndpointMappings(ReviewController.class,
                endpoint("POST", "/api/courses/{courseId}/reviews"),
                endpoint("PUT", "/api/reviews/{reviewId}"),
                endpoint("DELETE", "/api/reviews/{reviewId}")
        );
    }
}
