package com.fudn.brainery.application.mapper;

import com.fudn.brainery.infrastructure.persistence.entity.RoleEntity;
import org.springframework.stereotype.Component;

@Component
public class RoleMapper implements BaseMapper<RoleEntity, RoleEntity, Void> {

    @Override
    public RoleEntity toDomain(RoleEntity entity) {
        return entity;
    }

    @Override
    public RoleEntity toEntity(RoleEntity domain) {
        return domain;
    }

    @Override
    public Void toResponse(RoleEntity domain) {
        return null;
    }
}
