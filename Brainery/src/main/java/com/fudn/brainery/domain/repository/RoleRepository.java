package com.fudn.brainery.domain.repository;

import com.fudn.brainery.domain.enumtype.RoleName;
import com.fudn.brainery.infrastructure.persistence.entity.RoleEntity;
import java.util.Optional;

public interface RoleRepository extends BaseRepository<RoleEntity, String> {
    Optional<RoleEntity> findByName(RoleName name);
}
