package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.LessonRequest;
import java.time.Duration;
import java.util.UUID;

/**
 * Lesson response that can contain either full content or metadata depending on access rules.
 */
public record LessonResponse(
        UUID id,
        UUID sectionId,
        String title,
        String videoUrl,
        String thumbnailUrl,
        Duration duration,
        String content,
        Integer sortOrder,
        String lessonType,
        String videoQuality,
        Boolean isPreview,
        String transcriptUrl,
        Boolean fullAccess
) {
    public static LessonResponse empty(UUID id) {
        return new LessonResponse(id, null, null, null, null, null, null, null, null, null, false, null, false);
    }

    public static LessonResponse fromRequest(UUID id, UUID sectionId, LessonRequest request, boolean fullAccess) {
        return new LessonResponse(id, sectionId, request.title(), request.videoUrl(), request.thumbnailUrl(), request.duration(),
                request.content(), request.sortOrder(), request.lessonType(), request.videoQuality(), request.isPreview(),
                request.transcriptUrl(), fullAccess);
    }
}
