package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.repository.AdminUserRepository;
import com.fudn.brainery.presentation.request.UserRolesRequest;
import com.fudn.brainery.presentation.request.UserStatusRequest;
import com.fudn.brainery.presentation.response.AdminUserResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminUserService {

    private final AdminUserRepository repository;
    private final AuditLogService auditLogService;

    public AdminUserService(AdminUserRepository repository, AuditLogService auditLogService) {
        this.repository = repository;
        this.auditLogService = auditLogService;
    }

    public Page<AdminUserResponse> findAdminUsers(Pageable pageable) { return repository.findAdminUsers(pageable); }
    public AdminUserResponse findAdminUser(UUID userId) { return repository.findAdminUser(userId); }

    @Transactional
    public AdminUserResponse updateUserStatus(String actorEmail, UUID userId, UserStatusRequest request) {
        AdminUserResponse response = repository.updateUserStatus(userId, request);
        auditLogService.record(actorEmail, userId, "USER_STATUS_CHANGE", "User", userId.toString(), "Admin changed user status to " + request.status());
        return response;
    }

    @Transactional
    public AdminUserResponse updateUserRoles(String actorEmail, UUID userId, UserRolesRequest request) {
        AdminUserResponse response = repository.updateUserRoles(userId, request);
        auditLogService.record(actorEmail, userId, "USER_ROLE_CHANGE", "User", userId.toString(), "Admin changed user roles");
        return response;
    }

    @Transactional
    public void deleteUser(String actorEmail, UUID userId) {
        repository.deleteUser(userId);
        auditLogService.record(actorEmail, userId, "USER_DELETE", "User", userId.toString(), "Admin deleted user");
    }
}