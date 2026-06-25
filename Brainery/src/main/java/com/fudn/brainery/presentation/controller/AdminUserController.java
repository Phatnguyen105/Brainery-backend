package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.AdminUserService;
import com.fudn.brainery.presentation.request.UserRolesRequest;
import com.fudn.brainery.presentation.request.UserStatusRequest;
import com.fudn.brainery.presentation.response.AdminUserResponse;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController extends BaseController {

    private final AdminUserService adminUserService;

    public AdminUserController(AdminUserService adminUserService) {
        this.adminUserService = adminUserService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<AdminUserResponse>>> users(Pageable pageable) {
        return ok(PageResponse.from(adminUserService.findAdminUsers(pageable)));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<AdminUserResponse>> user(@PathVariable UUID userId) {
        return ok(adminUserService.findAdminUser(userId));
    }

    @PatchMapping("/{userId}/status")
    public ResponseEntity<ApiResponse<AdminUserResponse>> status(Principal principal, @PathVariable UUID userId, @Valid @RequestBody UserStatusRequest request) {
        return ok(adminUserService.updateUserStatus(principal.getName(), userId, request));
    }

    @PatchMapping("/{userId}/roles")
    public ResponseEntity<ApiResponse<AdminUserResponse>> roles(Principal principal, @PathVariable UUID userId, @Valid @RequestBody UserRolesRequest request) {
        return ok(adminUserService.updateUserRoles(principal.getName(), userId, request));
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID userId) {
        adminUserService.deleteUser(principal.getName(), userId);
        return ok(null);
    }
}