package com.fudn.brainery.infrastructure.persistence.jpa;

import com.fudn.brainery.infrastructure.persistence.entity.RefreshTokenEntity;
import java.util.Optional;
public interface RefreshTokenJpaRepository extends BaseJpaRepository<RefreshTokenEntity, String> {
	Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);
}
