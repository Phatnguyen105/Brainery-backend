package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.LearningProgressRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for lesson and course learning progress.
 */
public record LearningProgressResponse(
        UUID targetId,
        Integer watchedSeconds,
        Integer lastPositionSeconds,
        BigDecimal completedPercent,
        Boolean completed,
        LocalDateTime updatedAt
) {
    public static LearningProgressResponse fromRequest(UUID lessonId, LearningProgressRequest request) {
        return new LearningProgressResponse(lessonId, request.watchedSeconds(), request.lastPositionSeconds(),
                request.completedPercent(), request.isCompleted(), LocalDateTime.now());
    }

    public static LearningProgressResponse empty(UUID targetId) {
        return new LearningProgressResponse(targetId, 0, 0, BigDecimal.ZERO, false, null);
    }

    public static LearningProgressResponse completed(UUID lessonId) {
        return new LearningProgressResponse(lessonId, null, null, BigDecimal.valueOf(100), true, LocalDateTime.now());
    }
}
