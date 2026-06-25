package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.NotificationRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for user and system notifications.
 */
public record NotificationResponse(UUID id, String title, String content, String notificationType, Boolean read, LocalDateTime createdAt) {
    public static NotificationResponse fromRequest(UUID id, NotificationRequest request) {
        return new NotificationResponse(id, request.title(), request.content(), request.notificationType(), false, LocalDateTime.now());
    }

    public static NotificationResponse read(UUID id) {
        return new NotificationResponse(id, null, null, null, true, LocalDateTime.now());
    }
}
