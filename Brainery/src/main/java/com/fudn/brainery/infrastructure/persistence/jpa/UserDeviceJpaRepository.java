package com.fudn.brainery.infrastructure.persistence.jpa;

import com.fudn.brainery.infrastructure.persistence.entity.UserDeviceEntity;
import java.util.Optional;
public interface UserDeviceJpaRepository extends BaseJpaRepository<UserDeviceEntity, String> {
    Optional<UserDeviceEntity> findByUser_IdAndDeviceId(String userId, String deviceId);
}
