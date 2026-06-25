package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.UserDeviceManagementRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class UserDeviceManagementService {
    private final UserDeviceManagementRepository repository;
    public UserDeviceManagementService(UserDeviceManagementRepository repository) { this.repository = repository; }
    public List<UserDeviceResponse> findMyDevices(String userEmail) { return repository.findMyDevices(userEmail); }
    @Transactional public UserDeviceResponse upsertDevice(String userEmail, UserDeviceUpsertRequest request) { return repository.upsertDevice(userEmail, request); }
    @Transactional public void deleteDevice(String userEmail, String deviceId) { repository.deleteDevice(userEmail, deviceId); }
}
