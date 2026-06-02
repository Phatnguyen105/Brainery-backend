package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.UserDeviceMapper;
import com.fudn.brainery.domain.repository.UserDeviceRepository;
import com.fudn.brainery.infrastructure.persistence.entity.UserDeviceEntity;
import com.fudn.brainery.infrastructure.persistence.jpa.UserDeviceJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UserDeviceRepositoryAdapter
        extends BaseRepositoryAdapter<UserDeviceEntity, UserDeviceEntity, String>
        implements UserDeviceRepository {

    private final UserDeviceJpaRepository userDeviceJpaRepository;

    public UserDeviceRepositoryAdapter(UserDeviceJpaRepository userDeviceJpaRepository, UserDeviceMapper userDeviceMapper) {
        super(userDeviceJpaRepository, userDeviceMapper);
        this.userDeviceJpaRepository = userDeviceJpaRepository;
    }

    @Override
    public Optional<UserDeviceEntity> findByUserIdAndDeviceId(String userId, String deviceId) {
        return userDeviceJpaRepository.findByUser_IdAndDeviceId(userId, deviceId);
    }
}
