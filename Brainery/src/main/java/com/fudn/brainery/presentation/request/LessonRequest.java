package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import java.time.Duration;

/**
 * Request for creating or updating lessons.
 */
public record LessonRequest(
        @NotBlank(message = "{validation.title_required}") String title,
        String videoUrl,
        String thumbnailUrl,
        Duration duration,
        String content,
        Integer sortOrder,
        String lessonType,
        String videoQuality,
        Boolean isPreview,
        String transcriptUrl
) {
}
