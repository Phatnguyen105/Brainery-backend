package com.fudn.brainery.infrastructure.persistence.jpa;

import com.fudn.brainery.infrastructure.persistence.entity.UserEntity;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;

public interface UserJpaRepository extends BaseJpaRepository<UserEntity, String> {

    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    Optional<UserEntity> findByEmail(String email);

    @EntityGraph(attributePaths = {"userRoles", "userRoles.role"})
    Optional<UserEntity> findById(String id);

    boolean existsByEmail(String email);
}
