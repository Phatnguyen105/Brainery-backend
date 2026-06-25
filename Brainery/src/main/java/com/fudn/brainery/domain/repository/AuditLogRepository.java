package com.fudn.brainery.domain.repository;

import com.fudn.brainery.infrastructure.persistence.entity.AuditLogEntity;
import com.fudn.brainery.presentation.request.AuditLogSearchRequest;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/** Persistence port for writing and filtering audit log records. */
public interface AuditLogRepository {

    Page<AuditLogResponse> findAuditLogs(AuditLogSearchRequest request, Pageable pageable);

    AuditLogEntity save(AuditLogEntity auditLog);
}