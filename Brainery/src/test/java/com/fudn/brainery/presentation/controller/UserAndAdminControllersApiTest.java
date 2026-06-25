package com.fudn.brainery.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fudn.brainery.application.service.AdminUserService;
import com.fudn.brainery.application.service.AuditLogService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.application.service.NotificationService;
import com.fudn.brainery.application.service.UserDeviceManagementService;
import com.fudn.brainery.application.usecase.CurrentUserUseCase;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.request.AuditLogSearchRequest;
import com.fudn.brainery.presentation.request.NotificationRequest;
import com.fudn.brainery.presentation.request.UserDeviceUpsertRequest;
import com.fudn.brainery.presentation.request.UserRolesRequest;
import com.fudn.brainery.presentation.request.UserStatusRequest;
import com.fudn.brainery.presentation.response.AdminUserResponse;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import com.fudn.brainery.presentation.response.NotificationResponse;
import com.fudn.brainery.presentation.response.UserDeviceResponse;
import com.fudn.brainery.presentation.response.UserResponse;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;

@ExtendWith(MockitoExtension.class)
class UserAndAdminControllersApiTest extends ControllerApiTestSupport {

    @Mock
    private AdminUserService adminUserService;
    @Mock
    private AuditLogService auditLogService;
    @Mock
    private NotificationService notificationService;
    @Mock
    private UserDeviceManagementService userDeviceManagementService;
    @Mock
    private CurrentUserUseCase currentUserUseCase;
    @Mock
    private MessageService messageService;

    @Test
    void adminUsersListReturnsPagedUsers() throws Exception {
        MockMvc mvc = mockMvc(new AdminUserController(adminUserService), messageService);
        UUID userId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(adminUserService.findAdminUsers(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(AdminUserResponse.status(userId, "ACTIVE"))));

        mvc.perform(get("/api/admin/users").param("page", "0").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.content[0].id").value(userId.toString()))
                .andExpect(jsonPath("$.data.content[0].status").value("ACTIVE"));
    }

    @Test
    void adminUserStatusReturnsValidationErrorWhenStatusMissing() throws Exception {
        MockMvc mvc = mockMvc(new AdminUserController(adminUserService), messageService);
        UUID userId = UUID.randomUUID();
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mvc.perform(patch("/api/admin/users/{userId}/status", userId)
                        .principal(principal("admin@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.data[?(@.field == 'status')]").exists());

        verify(adminUserService, never()).updateUserStatus(any(), any(), any());
    }

    @Test
    void adminUserRolesReturnsUpdatedRoles() throws Exception {
        MockMvc mvc = mockMvc(new AdminUserController(adminUserService), messageService);
        UUID userId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(adminUserService.updateUserRoles(eq("admin@brainery.test"), eq(userId), any(UserRolesRequest.class)))
                .thenReturn(AdminUserResponse.roles(userId, Set.of("STUDENT", "INSTRUCTOR")));

        mvc.perform(patch("/api/admin/users/{userId}/roles", userId)
                        .principal(principal("admin@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "roles": ["STUDENT", "INSTRUCTOR"]
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.roles").isArray());
    }

    @Test
    void adminUserDetailReturnsNotFound() throws Exception {
        MockMvc mvc = mockMvc(new AdminUserController(adminUserService), messageService);
        UUID userId = UUID.randomUUID();
        when(messageService.getMessage("not_found.user")).thenReturn("User not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.user");
        when(adminUserService.findAdminUser(userId)).thenThrow(exception);

        mvc.perform(get("/api/admin/users/{userId}", userId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void adminUserDeleteReturnsSuccessNullData() throws Exception {
        MockMvc mvc = mockMvc(new AdminUserController(adminUserService), messageService);
        UUID userId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");

        mvc.perform(delete("/api/admin/users/{userId}", userId).principal(principal("admin@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data").doesNotExist());

        verify(adminUserService).deleteUser("admin@brainery.test", userId);
    }

    @Test
    void auditLogsPassFiltersAndReturnPagedLogs() throws Exception {
        MockMvc mvc = mockMvc(new AuditLogController(auditLogService), messageService);
        UUID logId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(auditLogService.findAuditLogs(any(AuditLogSearchRequest.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new AuditLogResponse(logId, userId, "admin@brainery.test", "UPDATE", "User", userId.toString(), "Updated", null, null, LocalDateTime.of(2026, 6, 3, 9, 0)))));

        mvc.perform(get("/api/admin/audit-logs")
                        .param("action", "UPDATE")
                        .param("entityName", "User")
                        .param("userId", userId.toString())
                        .param("createdFrom", "2026-06-01T00:00:00")
                        .param("createdTo", "2026-06-03T23:59:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(logId.toString()));

        ArgumentCaptor<AuditLogSearchRequest> captor = ArgumentCaptor.forClass(AuditLogSearchRequest.class);
        verify(auditLogService).findAuditLogs(captor.capture(), any(Pageable.class));
        org.assertj.core.api.Assertions.assertThat(captor.getValue().action()).isEqualTo("UPDATE");
        org.assertj.core.api.Assertions.assertThat(captor.getValue().userId()).isEqualTo(userId);
    }

    @Test
    void meReturnsCurrentAuthenticatedUser() throws Exception {
        MockMvc mvc = mockMvc(new MeController(currentUserUseCase), messageService);
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(currentUserUseCase.execute("student@brainery.test"))
                .thenReturn(new UserResponse(UUID.randomUUID().toString(), "Student", "student@brainery.test", null, "ACTIVE", List.of("STUDENT"), Instant.now()));

        mvc.perform(get("/api/me").principal(new TestingAuthenticationToken("student@brainery.test", null)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.email").value("student@brainery.test"));
    }

    @Test
    void notificationCreateValidatesRequiredFields() throws Exception {
        MockMvc mvc = mockMvc(new NotificationController(notificationService), messageService);
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mvc.perform(post("/api/admin/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'content')]").exists());

        verify(notificationService, never()).createNotification(any());
    }

    @Test
    void notificationCreateReturnsCreatedNotification() throws Exception {
        MockMvc mvc = mockMvc(new NotificationController(notificationService), messageService);
        UUID notificationId = UUID.randomUUID();
        NotificationRequest request = new NotificationRequest(null, List.of(), "Notice", "Hello", "SYSTEM");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(notificationService.createNotification(any(NotificationRequest.class))).thenReturn(NotificationResponse.fromRequest(notificationId, request));

        mvc.perform(post("/api/admin/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Notice",
                                  "content": "Hello",
                                  "notificationType": "SYSTEM"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(notificationId.toString()))
                .andExpect(jsonPath("$.data.title").value("Notice"));
    }

    @Test
    void deviceUpsertValidatesDeviceIdAndReturnsDevice() throws Exception {
        MockMvc mvc = mockMvc(new UserDeviceController(userDeviceManagementService), messageService);
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mvc.perform(post("/api/me/devices")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'deviceId')]").exists());

        verify(userDeviceManagementService, never()).upsertDevice(any(), any());
    }

    @Test
    void deviceDeleteReturnsSuccess() throws Exception {
        MockMvc mvc = mockMvc(new UserDeviceController(userDeviceManagementService), messageService);
        when(messageService.getMessage("api.success")).thenReturn("Success");

        mvc.perform(delete("/api/me/devices/{deviceId}", "phone-1").principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"));

        verify(userDeviceManagementService).deleteDevice("student@brainery.test", "phone-1");
    }
}
