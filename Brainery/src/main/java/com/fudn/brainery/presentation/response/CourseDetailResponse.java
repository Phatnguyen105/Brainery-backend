package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.CourseCreateRequest;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Course detail response including instructor, category, tags, sections, and public lessons.
 */
public record CourseDetailResponse(
        UUID id,
        UUID categoryId,
        UUID instructorId,
        String title,
        String slug,
        String description,
        String level,
        BigDecimal price,
        String courseImageUrl,
        String previewVideoUrl,
        String status,
        Boolean isFeatured,
        List<LookupResponse> tags,
        List<CourseSectionResponse> sections
) {
    public static CourseDetailResponse empty(UUID id) {
        return empty(id, null);
    }

    public static CourseDetailResponse empty(UUID id, String status) {
        return new CourseDetailResponse(id, null, null, null, null, null, null, null, null, null, status, false, List.of(), List.of());
    }

    public static CourseDetailResponse fromRequest(UUID id, UUID instructorId, CourseCreateRequest request) {
        return new CourseDetailResponse(
                id,
                request.categoryId(),
                instructorId,
                request.title(),
                request.slug(),
                request.description(),
                request.level(),
                request.price(),
                request.courseImageUrl(),
                request.previewVideoUrl(),
                request.status(),
                request.isFeatured(),
                List.of(),
                List.of()
        );
    }
}
