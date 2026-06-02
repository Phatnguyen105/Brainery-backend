package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.RefreshTokenMapper;
import com.fudn.brainery.domain.repository.RefreshTokenRepository;
import com.fudn.brainery.infrastructure.persistence.entity.RefreshTokenEntity;
import com.fudn.brainery.infrastructure.persistence.jpa.RefreshTokenJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class RefreshTokenRepositoryAdapter
        extends BaseRepositoryAdapter<RefreshTokenEntity, RefreshTokenEntity, String>
        implements RefreshTokenRepository {

    private final RefreshTokenJpaRepository refreshTokenJpaRepository;

    public RefreshTokenRepositoryAdapter(
            RefreshTokenJpaRepository refreshTokenJpaRepository,
            RefreshTokenMapper refreshTokenMapper
    ) {
        super(refreshTokenJpaRepository, refreshTokenMapper);
        this.refreshTokenJpaRepository = refreshTokenJpaRepository;
    }

    @Override
    public Optional<RefreshTokenEntity> findByTokenHash(String tokenHash) {
        return refreshTokenJpaRepository.findByTokenHash(tokenHash);
    }
}
