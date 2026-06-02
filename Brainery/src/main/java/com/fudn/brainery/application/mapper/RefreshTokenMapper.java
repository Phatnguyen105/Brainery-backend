package com.fudn.brainery.application.mapper;

import com.fudn.brainery.infrastructure.persistence.entity.RefreshTokenEntity;
import org.springframework.stereotype.Component;

@Component
public class RefreshTokenMapper implements BaseMapper<RefreshTokenEntity, RefreshTokenEntity, Void> {

    @Override
    public RefreshTokenEntity toDomain(RefreshTokenEntity entity) {
        return entity;
    }

    @Override
    public RefreshTokenEntity toEntity(RefreshTokenEntity domain) {
        return domain;
    }

    @Override
    public Void toResponse(RefreshTokenEntity domain) {
        return null;
    }
}
