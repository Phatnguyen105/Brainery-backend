package com.fudn.brainery.presentation.request;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuditLogSearchRequest(String action, String entityName, UUID userId, LocalDateTime createdFrom, LocalDateTime createdTo) {
}