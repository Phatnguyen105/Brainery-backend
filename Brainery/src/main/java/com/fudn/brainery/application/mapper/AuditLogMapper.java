package com.fudn.brainery.application.mapper;

import com.fudn.brainery.infrastructure.persistence.entity.AuditLogEntity;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class AuditLogMapper {
    public AuditLogResponse toResponse(AuditLogEntity entity) {
        return new AuditLogResponse(parseUuid(entity.getId()), parseUuid(entity.getUserId()), entity.getActorEmail(), entity.getAction(), entity.getEntityName(), entity.getEntityId(), entity.getDescription(), entity.getIpAddress(), entity.getUserAgent(), entity.getCreatedAt() == null ? null : LocalDateTime.ofInstant(entity.getCreatedAt(), ZoneId.systemDefault()));
    }
    private UUID parseUuid(String value) { try { return value == null || value.isBlank() ? null : UUID.fromString(value); } catch (IllegalArgumentException ex) { return null; } }
}