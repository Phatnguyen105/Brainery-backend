package com.fudn.brainery.presentation.response;

import com.fudn.brainery.domain.enumtype.EnrollmentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Returns the access grant created for a course enrollment.
 */
public class EnrollmentResponse {

    private final UUID id;
    private final UUID userId;
    private final UUID courseId;
    private final EnrollmentStatus status;
    private final BigDecimal progress;
    private final LocalDateTime enrolledAt;

    public EnrollmentResponse(
            UUID id,
            UUID userId,
            UUID courseId,
            EnrollmentStatus status,
            BigDecimal progress,
            LocalDateTime enrolledAt
    ) {
        this.id = id;
        this.userId = userId;
        this.courseId = courseId;
        this.status = status;
        this.progress = progress;
        this.enrolledAt = enrolledAt;
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getCourseId() {
        return courseId;
    }

    public EnrollmentStatus getStatus() {
        return status;
    }

    public BigDecimal getProgress() {
        return progress;
    }

    public LocalDateTime getEnrolledAt() {
        return enrolledAt;
    }
}
