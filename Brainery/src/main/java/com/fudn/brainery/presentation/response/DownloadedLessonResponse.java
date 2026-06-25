package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.DownloadedLessonRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for offline downloaded lessons per user device.
 */
public record DownloadedLessonResponse(UUID id, String deviceId, UUID lessonId, LocalDateTime expireAt, Long fileSize, String status) {
    public static DownloadedLessonResponse fromRequest(UUID id, DownloadedLessonRequest request) {
        return new DownloadedLessonResponse(id, request.deviceId(), request.lessonId(), request.expireAt(), request.fileSize(), "ACTIVE");
    }

    public static DownloadedLessonResponse removed(UUID id) {
        return new DownloadedLessonResponse(id, null, null, null, null, "REMOVED");
    }
}
