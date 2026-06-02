package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

/**
 * Carries the course selected by an authenticated user for direct enrollment.
 */
public class EnrollCourseRequest {

    @NotNull(message = "{validation.course_id_required}")
    private UUID courseId;

    public UUID getCourseId() {
        return courseId;
    }

    public void setCourseId(UUID courseId) {
        this.courseId = courseId;
    }
}
