package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.AdminUserRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.UserRolesRequest;
import com.fudn.brainery.presentation.request.UserStatusRequest;
import com.fudn.brainery.presentation.response.AdminUserResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class AdminUserRepositoryAdapter implements AdminUserRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public AdminUserRepositoryAdapter(NamedParameterJdbcTemplate jdbcTemplate, MessageResolver messageResolver) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public Page<AdminUserResponse> findAdminUsers(Pageable pageable) {
        Map<String, Object> params = new HashMap<>();
        params.put("limit", pageable.getPageSize());
        params.put("offset", pageable.getOffset());

        String from = """
                FROM users u
                LEFT JOIN user_roles ur ON ur.user_id = u.id
                LEFT JOIN roles r ON r.role_id = ur.role_id
                WHERE u.deleted_at IS NULL
                """;
        String sql = """
                SELECT u.id, u.full_name, u.email, u.status,
                       GROUP_CONCAT(DISTINCT r.name ORDER BY r.name SEPARATOR ',') AS roles
                %s
                GROUP BY u.id, u.full_name, u.email, u.status, u.created_at
                ORDER BY u.created_at DESC
                LIMIT :limit OFFSET :offset
                """.formatted(from);

        Long total = jdbcTemplate.queryForObject(
                "SELECT COUNT(DISTINCT u.id) " + from,
                params,
                Long.class
        );
        return new PageImpl<>(jdbcTemplate.query(sql, params, this::mapUser), pageable, total == null ? 0 : total);
    }

    @Override
    public AdminUserResponse findAdminUser(UUID userId) {
        List<AdminUserResponse> users = jdbcTemplate.query(
                """
                SELECT u.id, u.full_name, u.email, u.status,
                       GROUP_CONCAT(DISTINCT r.name ORDER BY r.name SEPARATOR ',') AS roles
                FROM users u
                LEFT JOIN user_roles ur ON ur.user_id = u.id
                LEFT JOIN roles r ON r.role_id = ur.role_id
                WHERE u.id = :userId AND u.deleted_at IS NULL
                GROUP BY u.id, u.full_name, u.email, u.status
                """,
                Map.of("userId", userId.toString()),
                this::mapUser
        );
        if (users.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.user");
        }
        return users.getFirst();
    }

    @Override
    public AdminUserResponse updateUserStatus(UUID userId, UserStatusRequest request) {
        ensureUserExists(userId);
        jdbcTemplate.update(
                "UPDATE users SET status = :status WHERE id = :userId AND deleted_at IS NULL",
                new MapSqlParameterSource()
                        .addValue("userId", userId.toString())
                        .addValue("status", normalizeStatus(request.status()))
        );
        return findAdminUser(userId);
    }

    @Override
    public AdminUserResponse updateUserRoles(UUID userId, UserRolesRequest request) {
        ensureUserExists(userId);
        Set<String> roles = normalizeRoles(request.roles());
        List<String> roleIds = jdbcTemplate.queryForList(
                "SELECT role_id FROM roles WHERE name IN (:roles)",
                Map.of("roles", roles),
                String.class
        );
        if (roleIds.size() != roles.size()) {
            throw new BadRequestException(messageResolver, "bad_request.role_invalid");
        }

        jdbcTemplate.update("DELETE FROM user_roles WHERE user_id = :userId", Map.of("userId", userId.toString()));
        for (String roleId : roleIds) {
            UUID userRoleId = UUID.randomUUID();
            jdbcTemplate.update(
                    """
                    INSERT INTO user_roles (id, user_role_id, user_id, role_id)
                    VALUES (:id, :userRoleId, :userId, :roleId)
                    """,
                    new MapSqlParameterSource()
                            .addValue("id", userRoleId.toString())
                            .addValue("userRoleId", userRoleId.toString())
                            .addValue("userId", userId.toString())
                            .addValue("roleId", roleId)
            );
        }
        return findAdminUser(userId);
    }

    @Override
    public void deleteUser(UUID userId) {
        ensureUserExists(userId);
        jdbcTemplate.update(
                "UPDATE users SET deleted_at = CURRENT_TIMESTAMP, status = 'INACTIVE' WHERE id = :userId",
                Map.of("userId", userId.toString())
        );
    }

    private AdminUserResponse mapUser(ResultSet rs, int rowNum) throws SQLException {
        return new AdminUserResponse(
                UUID.fromString(rs.getString("id")),
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("status"),
                splitRoles(rs.getString("roles"))
        );
    }

    private Set<String> splitRoles(String roles) {
        Set<String> result = new LinkedHashSet<>();
        if (roles == null || roles.isBlank()) {
            return result;
        }
        for (String role : roles.split(",")) {
            if (!role.isBlank()) {
                result.add(role.trim());
            }
        }
        return result;
    }

    private void ensureUserExists(UUID userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE id = :userId AND deleted_at IS NULL",
                Map.of("userId", userId.toString()),
                Integer.class
        );
        if (count == null || count == 0) {
            throw new NotFoundException(messageResolver, "not_found.user");
        }
    }

    private String normalizeStatus(String status) {
        if (status == null) {
            throw new BadRequestException(messageResolver, "bad_request.status_invalid");
        }
        return switch (status.trim().toUpperCase()) {
            case "ACTIVE" -> "ACTIVE";
            case "INACTIVE" -> "INACTIVE";
            case "BANNED" -> "BANNED";
            default -> throw new BadRequestException(messageResolver, "bad_request.status_invalid");
        };
    }

    private Set<String> normalizeRoles(Set<String> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new BadRequestException(messageResolver, "bad_request.role_required");
        }
        Set<String> normalized = new LinkedHashSet<>();
        for (String role : roles) {
            if (role == null || role.isBlank()) {
                continue;
            }
            normalized.add(role.trim().toUpperCase().replaceFirst("^ROLE_", ""));
        }
        if (normalized.isEmpty()) {
            throw new BadRequestException(messageResolver, "bad_request.role_required");
        }
        return normalized;
    }
}
