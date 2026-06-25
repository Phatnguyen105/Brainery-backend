package com.fudn.brainery.domain.repository;

import com.fudn.brainery.presentation.request.UserRolesRequest;
import com.fudn.brainery.presentation.request.UserStatusRequest;
import com.fudn.brainery.presentation.response.AdminUserResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminUserRepository {
    Page<AdminUserResponse> findAdminUsers(Pageable pageable);
    AdminUserResponse findAdminUser(UUID userId);
    AdminUserResponse updateUserStatus(UUID userId, UserStatusRequest request);
    AdminUserResponse updateUserRoles(UUID userId, UserRolesRequest request);
    void deleteUser(UUID userId);
}
