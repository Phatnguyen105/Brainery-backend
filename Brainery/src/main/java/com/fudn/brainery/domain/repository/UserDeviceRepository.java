package com.fudn.brainery.domain.repository;

import com.fudn.brainery.infrastructure.persistence.entity.UserDeviceEntity;
import java.util.Optional;

public interface UserDeviceRepository extends BaseRepository<UserDeviceEntity, String> {
    Optional<UserDeviceEntity> findByUserIdAndDeviceId(String userId, String deviceId);
}
