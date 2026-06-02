package com.fudn.brainery.application.mapper;

import com.fudn.brainery.infrastructure.persistence.entity.UserDeviceEntity;
import org.springframework.stereotype.Component;

@Component
public class UserDeviceMapper implements BaseMapper<UserDeviceEntity, UserDeviceEntity, Void> {

    @Override
    public UserDeviceEntity toDomain(UserDeviceEntity entity) {
        return entity;
    }

    @Override
    public UserDeviceEntity toEntity(UserDeviceEntity domain) {
        return domain;
    }

    @Override
    public Void toResponse(UserDeviceEntity domain) {
        return null;
    }
}
