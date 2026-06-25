package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.SectionRequest;
import java.util.List;
import java.util.UUID;

/**
 * Response for course section metadata and contained public lessons.
 */
public record CourseSectionResponse(UUID id, UUID courseId, String title, Integer sortOrder, List<LessonResponse> lessons) {
    public static CourseSectionResponse fromRequest(UUID id, UUID courseId, SectionRequest request) {
        return new CourseSectionResponse(id, courseId, request.title(), request.sortOrder(), List.of());
    }
}
