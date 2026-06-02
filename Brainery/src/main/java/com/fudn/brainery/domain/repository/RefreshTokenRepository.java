package com.fudn.brainery.domain.repository;

import com.fudn.brainery.infrastructure.persistence.entity.RefreshTokenEntity;
import java.util.Optional;

public interface RefreshTokenRepository extends BaseRepository<RefreshTokenEntity, String> {
    Optional<RefreshTokenEntity> findByTokenHash(String tokenHash);
}
