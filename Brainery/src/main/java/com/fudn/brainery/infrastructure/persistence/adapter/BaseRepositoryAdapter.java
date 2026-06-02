package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.application.mapper.BaseMapper;
import com.fudn.brainery.domain.repository.BaseRepository;
import com.fudn.brainery.infrastructure.persistence.jpa.BaseJpaRepository;
import java.util.Optional;

public abstract class BaseRepositoryAdapter<DOMAIN, ENTITY, ID> implements BaseRepository<DOMAIN, ID> {

    private final BaseJpaRepository<ENTITY, ID> baseJpaRepository;
    private final BaseMapper<DOMAIN, ENTITY, ?> baseMapper;

    protected BaseRepositoryAdapter(
            BaseJpaRepository<ENTITY, ID> baseJpaRepository,
            BaseMapper<DOMAIN, ENTITY, ?> baseMapper
    ) {
        this.baseJpaRepository = baseJpaRepository;
        this.baseMapper = baseMapper;
    }

    @Override
    public Optional<DOMAIN> findById(ID id) {
        return baseJpaRepository.findById(id).map(baseMapper::toDomain);
    }

    @Override
    public DOMAIN save(DOMAIN model) {
        ENTITY saved = baseJpaRepository.save(baseMapper.toEntity(model));
        return baseMapper.toDomain(saved);
    }

    @Override
    public void deleteById(ID id) {
        baseJpaRepository.deleteById(id);
    }

    @Override
    public boolean existsById(ID id) {
        return baseJpaRepository.existsById(id);
    }

    protected BaseJpaRepository<ENTITY, ID> getRepository() {
        return baseJpaRepository;
    }

    protected BaseMapper<DOMAIN, ENTITY, ?> getMapper() {
        return baseMapper;
    }
}
