package com.fudn.brainery.infrastructure.persistence.jpa;

import com.fudn.brainery.infrastructure.persistence.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AuditLogJpaRepository extends BaseJpaRepository<AuditLogEntity, String>, JpaSpecificationExecutor<AuditLogEntity> {
}