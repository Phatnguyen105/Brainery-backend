package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.UserDeviceUpsertRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for mobile devices linked to the current user.
 */
public record UserDeviceResponse(UUID id, String deviceId, String platform, String deviceName, String appVersion, LocalDateTime lastSeenAt) {
    public static UserDeviceResponse fromRequest(UUID id, UserDeviceUpsertRequest request) {
        return new UserDeviceResponse(id, request.deviceId(), request.platform(), request.deviceName(), request.appVersion(), LocalDateTime.now());
    }
}
