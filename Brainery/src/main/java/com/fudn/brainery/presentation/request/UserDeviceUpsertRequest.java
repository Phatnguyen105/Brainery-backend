package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request for registering or updating a mobile device.
 */
public record UserDeviceUpsertRequest(
        @NotBlank(message = "{validation.device_id_required}") String deviceId,
        String deviceToken,
        String platform,
        String deviceName,
        String appVersion
) {
}
