package com.fudn.brainery.infrastructure.persistence.jpa;

import com.fudn.brainery.domain.enumtype.RoleName;
import com.fudn.brainery.infrastructure.persistence.entity.RoleEntity;
import java.util.Optional;
public interface RoleJpaRepository extends BaseJpaRepository<RoleEntity, String> {
    Optional<RoleEntity> findByName(RoleName name);
}
