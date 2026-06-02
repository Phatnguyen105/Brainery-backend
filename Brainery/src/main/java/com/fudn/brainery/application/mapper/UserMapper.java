package com.fudn.brainery.application.mapper;

import com.fudn.brainery.infrastructure.persistence.entity.UserEntity;
import com.fudn.brainery.presentation.response.UserResponse;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class UserMapper implements BaseMapper<UserEntity, UserEntity, UserResponse> {

    @Override
    public UserEntity toDomain(UserEntity entity) {
        return entity;
    }

    @Override
    public UserEntity toEntity(UserEntity domain) {
        return domain;
    }

    @Override
    public UserResponse toResponse(UserEntity domain) {
        List<String> roles = domain.getUserRoles().stream()
                .map(userRole -> userRole.getRole().getName().name())
                .collect(Collectors.toList());

        return new UserResponse(
                domain.getId(),
                domain.getFullName(),
                domain.getEmail(),
                domain.getPhoneNumber(),
                domain.getStatus().name(),
                roles,
                domain.getCreatedAt()
        );
    }
}
