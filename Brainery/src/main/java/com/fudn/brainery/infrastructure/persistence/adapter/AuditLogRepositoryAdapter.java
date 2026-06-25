package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.AuditLogMapper;
import com.fudn.brainery.domain.repository.AuditLogRepository;
import com.fudn.brainery.infrastructure.persistence.entity.AuditLogEntity;
import com.fudn.brainery.infrastructure.persistence.jpa.AuditLogJpaRepository;
import com.fudn.brainery.presentation.request.AuditLogSearchRequest;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import jakarta.persistence.criteria.Predicate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;

/** JPA adapter for audit log filtering and persistence. */
@Repository
public class AuditLogRepositoryAdapter implements AuditLogRepository {

    private final AuditLogJpaRepository auditLogJpaRepository;
    private final AuditLogMapper auditLogMapper;

    public AuditLogRepositoryAdapter(AuditLogJpaRepository auditLogJpaRepository, AuditLogMapper auditLogMapper) {
        this.auditLogJpaRepository = auditLogJpaRepository;
        this.auditLogMapper = auditLogMapper;
    }

    @Override
    public Page<AuditLogResponse> findAuditLogs(AuditLogSearchRequest request, Pageable pageable) {
        return auditLogJpaRepository.findAll(specification(request), pageable).map(auditLogMapper::toResponse);
    }

    @Override
    public AuditLogEntity save(AuditLogEntity auditLog) {
        return auditLogJpaRepository.save(auditLog);
    }

    private Specification<AuditLogEntity> specification(AuditLogSearchRequest request) {
        return (root, query, cb) -> {
            if (request == null) {
                return cb.conjunction();
            }
            List<Predicate> predicates = new ArrayList<>();
            if (request.action() != null && !request.action().isBlank()) {
                predicates.add(cb.equal(root.get("action"), request.action()));
            }
            if (request.entityName() != null && !request.entityName().isBlank()) {
                predicates.add(cb.equal(root.get("entityName"), request.entityName()));
            }
            if (request.userId() != null) {
                predicates.add(cb.equal(root.get("userId"), request.userId().toString()));
            }
            if (request.createdFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), request.createdFrom().atZone(ZoneId.systemDefault()).toInstant()));
            }
            if (request.createdTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), request.createdTo().atZone(ZoneId.systemDefault()).toInstant()));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }
}