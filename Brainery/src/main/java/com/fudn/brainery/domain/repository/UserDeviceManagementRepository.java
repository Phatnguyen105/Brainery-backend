package com.fudn.brainery.domain.repository;

import com.fudn.brainery.presentation.request.UserDeviceUpsertRequest;
import com.fudn.brainery.presentation.response.UserDeviceResponse;
import java.util.List;

public interface UserDeviceManagementRepository {
    List<UserDeviceResponse> findMyDevices(String userEmail);

    UserDeviceResponse upsertDevice(String userEmail, UserDeviceUpsertRequest request);

    void deleteDevice(String userEmail, String deviceId);
}
