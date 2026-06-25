package com.fudn.brainery.infrastructure.persistence.adapter;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.UserDeviceManagementRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.UserDeviceUpsertRequest;
import com.fudn.brainery.presentation.response.UserDeviceResponse;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

@Repository
public class UserDeviceManagementRepositoryAdapter implements UserDeviceManagementRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MessageResolver messageResolver;

    public UserDeviceManagementRepositoryAdapter(
            NamedParameterJdbcTemplate jdbcTemplate,
            MessageResolver messageResolver
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.messageResolver = messageResolver;
    }

    @Override
    public List<UserDeviceResponse> findMyDevices(String userEmail) {
        String userId = findUserId(userEmail);
        String sql = """
                SELECT id, device_id, platform, device_name, app_version,
                       COALESCE(last_seen_at, last_login_at, modified_at, created_at) AS last_seen_at
                FROM user_devices
                WHERE user_id = :userId AND deleted_at IS NULL AND is_active = 1
                ORDER BY COALESCE(last_seen_at, last_login_at, modified_at, created_at) DESC
                """;
        return jdbcTemplate.query(sql, Map.of("userId", userId), this::mapDevice);
    }

    @Override
    public UserDeviceResponse upsertDevice(String userEmail, UserDeviceUpsertRequest request) {
        String userId = findUserId(userEmail);
        String id = UUID.randomUUID().toString();
        String sql = """
                INSERT INTO user_devices
                    (id, device_id, user_id, device_token, platform, device_name, app_version,
                     last_login_at, last_seen_at, is_active, deleted_at)
                VALUES
                    (:id, :deviceId, :userId, :deviceToken, :platform, :deviceName, :appVersion,
                     CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 1, NULL)
                ON DUPLICATE KEY UPDATE
                    user_id = VALUES(user_id),
                    device_token = VALUES(device_token),
                    platform = VALUES(platform),
                    device_name = VALUES(device_name),
                    app_version = VALUES(app_version),
                    last_login_at = CURRENT_TIMESTAMP,
                    last_seen_at = CURRENT_TIMESTAMP,
                    is_active = 1,
                    deleted_at = NULL
                """;
        jdbcTemplate.update(
                sql,
                new MapSqlParameterSource()
                        .addValue("id", id)
                        .addValue("deviceId", request.deviceId())
                        .addValue("userId", userId)
                        .addValue("deviceToken", request.deviceToken())
                        .addValue("platform", platform(request.platform()))
                        .addValue("deviceName", request.deviceName())
                        .addValue("appVersion", request.appVersion())
        );
        return findDevice(userId, request.deviceId());
    }

    @Override
    public void deleteDevice(String userEmail, String deviceId) {
        String userId = findUserId(userEmail);
        int updated = jdbcTemplate.update(
                """
                UPDATE user_devices
                SET is_active = 0, deleted_at = CURRENT_TIMESTAMP
                WHERE user_id = :userId AND device_id = :deviceId AND deleted_at IS NULL
                """,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("deviceId", deviceId)
        );
        if (updated == 0) {
            throw new NotFoundException(messageResolver, "not_found.device");
        }
    }

    private String findUserId(String userEmail) {
        List<String> ids = jdbcTemplate.queryForList(
                "SELECT id FROM users WHERE email = :email AND deleted_at IS NULL",
                Map.of("email", userEmail),
                String.class
        );
        if (ids.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.user");
        }
        return ids.getFirst();
    }

    private UserDeviceResponse findDevice(String userId, String deviceId) {
        String sql = """
                SELECT id, device_id, platform, device_name, app_version,
                       COALESCE(last_seen_at, last_login_at, modified_at, created_at) AS last_seen_at
                FROM user_devices
                WHERE user_id = :userId AND device_id = :deviceId AND deleted_at IS NULL
                """;
        List<UserDeviceResponse> devices = jdbcTemplate.query(
                sql,
                new MapSqlParameterSource()
                        .addValue("userId", userId)
                        .addValue("deviceId", deviceId),
                this::mapDevice
        );
        if (devices.isEmpty()) {
            throw new NotFoundException(messageResolver, "not_found.device");
        }
        return devices.getFirst();
    }

    private String platform(String value) {
        if (!StringUtils.hasText(value)) {
            return "Android";
        }
        return switch (value) {
            case "Android", "iOS", "Web" -> value;
            default -> "Android";
        };
    }

    private UserDeviceResponse mapDevice(ResultSet rs, int rowNum) throws SQLException {
        Timestamp lastSeen = rs.getTimestamp("last_seen_at");
        return new UserDeviceResponse(
                UUID.fromString(rs.getString("id")),
                rs.getString("device_id"),
                rs.getString("platform"),
                rs.getString("device_name"),
                rs.getString("app_version"),
                lastSeen == null ? null : lastSeen.toLocalDateTime()
        );
    }
}
