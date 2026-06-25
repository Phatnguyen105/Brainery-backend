package com.fudn.brainery.presentation.response;

import java.time.LocalDateTime;
import java.util.UUID;

/** Response for admin audit log listing. */
public record AuditLogResponse(
        UUID id,
        UUID userId,
        String actorEmail,
        String action,
        String entityName,
        String entityId,
        String description,
        String ipAddress,
        String userAgent,
        LocalDateTime createdAt
) {
}