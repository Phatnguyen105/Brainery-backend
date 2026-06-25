package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.QuizRequest;
import java.util.UUID;

/**
 * Response for quiz metadata.
 */
public record QuizResponse(UUID id, UUID lessonId, String title, String description, Integer passingScore) {
    public static QuizResponse fromRequest(UUID id, UUID lessonId, QuizRequest request) {
        return new QuizResponse(id, lessonId, request.title(), request.description(), request.passingScore());
    }
}
