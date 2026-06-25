package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.UserDeviceManagementService;
import com.fudn.brainery.presentation.request.UserDeviceUpsertRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.UserDeviceResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Mobile device APIs scoped to the current user.
 */
@RestController
@RequestMapping("/api/me/devices")
@PreAuthorize("isAuthenticated()")
public class UserDeviceController extends BaseController {

    private final UserDeviceManagementService userDeviceManagementService;

    public UserDeviceController(UserDeviceManagementService userDeviceManagementService) {
        this.userDeviceManagementService = userDeviceManagementService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDeviceResponse>>> devices(Principal principal) {
        return ok(userDeviceManagementService.findMyDevices(principal.getName()));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDeviceResponse>> upsert(Principal principal, @Valid @RequestBody UserDeviceUpsertRequest request) {
        return ok(userDeviceManagementService.upsertDevice(principal.getName(), request));
    }

    @DeleteMapping("/{deviceId}")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable String deviceId) {
        userDeviceManagementService.deleteDevice(principal.getName(), deviceId);
        return ok(null);
    }
}
