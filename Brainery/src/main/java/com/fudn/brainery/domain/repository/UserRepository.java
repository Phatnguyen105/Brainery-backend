package com.fudn.brainery.domain.repository;

import com.fudn.brainery.infrastructure.persistence.entity.UserEntity;
import java.util.Optional;

public interface UserRepository extends BaseRepository<UserEntity, String> {
    Optional<UserEntity> findByIdWithRoles(String id);
    Optional<UserEntity> findByEmailWithRoles(String email);
    boolean existsByEmail(String email);
}
