package com.fudn.brainery.presentation.controller;

import org.junit.jupiter.api.Test;

class QuizControllerEndpointTest extends EndpointMappingTestSupport {

    @Test
    void exposesDocumentedQuizApis() {
        assertEndpointMappings(QuizController.class,
                endpoint("GET", "/api/lessons/{lessonId}/quizzes"),
                endpoint("POST", "/api/me/quizzes/{quizId}/submit"),
                endpoint("GET", "/api/me/quizzes/{quizId}/result"),
                endpoint("POST", "/api/instructor/lessons/{lessonId}/quizzes"),
                endpoint("PUT", "/api/instructor/quizzes/{quizId}"),
                endpoint("DELETE", "/api/instructor/quizzes/{quizId}")
        );
    }
}
