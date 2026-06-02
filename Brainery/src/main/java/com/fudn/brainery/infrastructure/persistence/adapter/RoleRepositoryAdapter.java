package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.RoleMapper;
import com.fudn.brainery.domain.enumtype.RoleName;
import com.fudn.brainery.domain.repository.RoleRepository;
import com.fudn.brainery.infrastructure.persistence.entity.RoleEntity;
import com.fudn.brainery.infrastructure.persistence.jpa.RoleJpaRepository;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class RoleRepositoryAdapter extends BaseRepositoryAdapter<RoleEntity, RoleEntity, String> implements RoleRepository {

    private final RoleJpaRepository roleJpaRepository;

    public RoleRepositoryAdapter(RoleJpaRepository roleJpaRepository, RoleMapper roleMapper) {
        super(roleJpaRepository, roleMapper);
        this.roleJpaRepository = roleJpaRepository;
    }

    @Override
    public Optional<RoleEntity> findByName(RoleName name) {
        return roleJpaRepository.findByName(name);
    }
}
