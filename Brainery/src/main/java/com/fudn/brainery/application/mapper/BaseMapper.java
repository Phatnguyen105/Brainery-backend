package com.fudn.brainery.application.mapper;

import java.util.List;

public interface BaseMapper<DOMAIN, ENTITY, RESPONSE> {

    DOMAIN toDomain(ENTITY entity);

    ENTITY toEntity(DOMAIN domain);

    RESPONSE toResponse(DOMAIN domain);

    default List<DOMAIN> toDomainList(List<ENTITY> entities) {
        if (entities == null) {
            return List.of();
        }
        return entities.stream().map(this::toDomain).toList();
    }

    default List<ENTITY> toEntityList(List<DOMAIN> domains) {
        if (domains == null) {
            return List.of();
        }
        return domains.stream().map(this::toEntity).toList();
    }

    default List<RESPONSE> toResponseList(List<DOMAIN> domains) {
        if (domains == null) {
            return List.of();
        }
        return domains.stream().map(this::toResponse).toList();
    }
}
