package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.CourseResourceRequest;
import java.util.UUID;

/**
 * Response for course or lesson resource files and links.
 */
public record CourseResourceResponse(
        UUID id,
        UUID courseId,
        UUID lessonId,
        String title,
        String resourceType,
        String resourceUrl,
        Long fileSize,
        Boolean isDownloadable
) {
    public static CourseResourceResponse fromRequest(UUID id, UUID courseId, UUID lessonId, CourseResourceRequest request) {
        return new CourseResourceResponse(id, courseId, lessonId, request.title(), request.resourceType(), request.resourceUrl(),
                request.fileSize(), request.isDownloadable());
    }
}
