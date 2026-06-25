package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.ReviewRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for course reviews.
 */
public record ReviewResponse(UUID id, UUID courseId, String userEmail, Integer rating, String content, LocalDateTime createdAt) {
    public static ReviewResponse fromRequest(UUID id, UUID courseId, String userEmail, ReviewRequest request) {
        return new ReviewResponse(id, courseId, userEmail, request.rating(), request.content(), LocalDateTime.now());
    }
}
