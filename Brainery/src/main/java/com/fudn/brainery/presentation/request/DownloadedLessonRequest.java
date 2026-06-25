package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Request for tracking offline lesson downloads per user device.
 */
public record DownloadedLessonRequest(
        @NotBlank(message = "{validation.device_id_required}") String deviceId,
        @NotNull(message = "{validation.lesson_id_required}") UUID lessonId,
        LocalDateTime expireAt,
        Long fileSize
) {
}
