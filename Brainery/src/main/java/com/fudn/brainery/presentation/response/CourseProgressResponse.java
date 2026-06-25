package com.fudn.brainery.presentation.response;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Response representing overall course progress, completed lessons, and detailed lesson progresses.
 */
public record CourseProgressResponse(
        UUID courseId,
        BigDecimal overallProgress,
        List<UUID> completedLessonIds,
        List<LessonProgressDto> lessonProgress
) {
    public record LessonProgressDto(
            UUID lessonId,
            Integer watchedSeconds,
            Integer lastPositionSeconds,
            BigDecimal completedPercent,
            Boolean completed
    ) {
    }
}
