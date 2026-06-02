package com.fudn.brainery.application.mapper;

import com.fudn.brainery.infrastructure.persistence.entity.UserRoleEntity;
import org.springframework.stereotype.Component;

@Component
public class UserRoleMapper implements BaseMapper<UserRoleEntity, UserRoleEntity, Void> {

    @Override
    public UserRoleEntity toDomain(UserRoleEntity entity) {
        return entity;
    }

    @Override
    public UserRoleEntity toEntity(UserRoleEntity domain) {
        return domain;
    }

    @Override
    public Void toResponse(UserRoleEntity domain) {
        return null;
    }
}
