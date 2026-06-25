package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.repository.AuditLogRepository;
import com.fudn.brainery.infrastructure.persistence.entity.AuditLogEntity;
import com.fudn.brainery.presentation.request.AuditLogSearchRequest;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Application service for querying and recording audit logs. */
@Service
public class AuditLogService {

    private final AuditLogRepository repository;

    public AuditLogService(AuditLogRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<AuditLogResponse> findAuditLogs(AuditLogSearchRequest request, Pageable pageable) {
        return repository.findAuditLogs(request, pageable);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void record(String actorEmail, UUID userId, String action, String entityName, String entityId, String description) {
        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setActorEmail(actorEmail);
        auditLog.setUserId(userId == null ? null : userId.toString());
        auditLog.setAction(action);
        auditLog.setEntityName(entityName);
        auditLog.setEntityId(entityId);
        auditLog.setDescription(description);
        repository.save(auditLog);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void recordSystem(String action, String entityName, String entityId, String description) {
        record("SYSTEM", null, action, entityName, entityId, description);
    }
}