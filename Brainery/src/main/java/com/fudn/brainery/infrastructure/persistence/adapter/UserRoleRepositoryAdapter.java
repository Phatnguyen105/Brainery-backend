package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.UserRoleMapper;
import com.fudn.brainery.domain.repository.UserRoleRepository;
import com.fudn.brainery.infrastructure.persistence.entity.UserRoleEntity;
import com.fudn.brainery.infrastructure.persistence.jpa.UserRoleJpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public class UserRoleRepositoryAdapter
        extends BaseRepositoryAdapter<UserRoleEntity, UserRoleEntity, String>
        implements UserRoleRepository {

    public UserRoleRepositoryAdapter(UserRoleJpaRepository userRoleJpaRepository, UserRoleMapper userRoleMapper) {
        super(userRoleJpaRepository, userRoleMapper);
    }
}
