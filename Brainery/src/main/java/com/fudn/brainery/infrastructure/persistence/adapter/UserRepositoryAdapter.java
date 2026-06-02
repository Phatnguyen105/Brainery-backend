package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.UserMapper;
import com.fudn.brainery.domain.repository.UserRepository;
import com.fudn.brainery.infrastructure.persistence.entity.UserEntity;
import com.fudn.brainery.infrastructure.persistence.jpa.UserJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepositoryAdapter extends BaseRepositoryAdapter<UserEntity, UserEntity, String> implements UserRepository {

    private final UserJpaRepository userJpaRepository;

    public UserRepositoryAdapter(UserJpaRepository userJpaRepository, UserMapper userMapper) {
        super(userJpaRepository, userMapper);
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    public Optional<UserEntity> findByIdWithRoles(String id) {
        return userJpaRepository.findById(id);
    }

    @Override
    public Optional<UserEntity> findByEmailWithRoles(String email) {
        return userJpaRepository.findByEmail(email);
    }

    @Override
    public boolean existsByEmail(String email) {
        return userJpaRepository.existsByEmail(email);
    }
}
