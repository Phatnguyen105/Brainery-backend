package com.fudn.brainery.presentation.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for a learner's status in a course.
 */
public record EnrollmentStatusResponse(
        UUID courseId,
        String status,
        BigDecimal progress,
        LocalDateTime enrolledAt,
        LocalDateTime completedAt,
        UUID lastLessonId,
        String lastLessonTitle
) {
    public static EnrollmentStatusResponse empty(UUID courseId) {
        return new EnrollmentStatusResponse(courseId, null, BigDecimal.ZERO, null, null, null, null);
    }
}
