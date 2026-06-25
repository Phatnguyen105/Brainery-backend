package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

/**
 * Request for creating system notifications.
 */
public record NotificationRequest(
        UUID userId,
        List<UUID> userIds,
        @NotBlank(message = "{validation.title_required}") String title,
        @NotBlank(message = "{validation.content_required}") String content,
        String notificationType
) {
}
