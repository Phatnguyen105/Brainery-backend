package com.fudn.brainery.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.application.service.AuditLogService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.presentation.request.AuditLogSearchRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class AuditLogControllerTest {

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private MessageService messageService;

    private AuditLogController controller;

    @BeforeEach
    void setUp() {
        controller = new AuditLogController(auditLogService);
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        when(messageService.getMessage("api.success")).thenReturn("Success");
    }

    @Test
    void logsWrapsPagedAuditLogsAndPassesFiltersToService() {
        UUID userId = UUID.randomUUID();
        LocalDateTime createdFrom = LocalDateTime.of(2026, 6, 1, 0, 0);
        LocalDateTime createdTo = LocalDateTime.of(2026, 6, 3, 23, 59);
        Pageable pageable = PageRequest.of(0, 20);
        AuditLogResponse auditLog = new AuditLogResponse(
                UUID.randomUUID(),
                userId,
                "admin@brainery.test",
                "UPDATE_USER",
                "User",
                userId.toString(),
                "Updated user",
                "127.0.0.1",
                "JUnit",
                LocalDateTime.of(2026, 6, 2, 10, 30)
        );
        when(auditLogService.findAuditLogs(org.mockito.ArgumentMatchers.any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(auditLog), pageable, 1));

        ResponseEntity<ApiResponse<PageResponse<AuditLogResponse>>> response = controller.logs(
                "UPDATE_USER",
                "User",
                userId,
                createdFrom,
                createdTo,
                pageable
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).isEqualTo("Success");
        assertThat(response.getBody().getData().getContent()).containsExactly(auditLog);
        assertThat(response.getBody().getData().getTotalElements()).isEqualTo(1);
        assertThat(response.getBody().getData().isFirst()).isTrue();
        assertThat(response.getBody().getData().isLast()).isTrue();

        ArgumentCaptor<AuditLogSearchRequest> requestCaptor = ArgumentCaptor.forClass(AuditLogSearchRequest.class);
        verify(auditLogService).findAuditLogs(requestCaptor.capture(), eq(pageable));
        AuditLogSearchRequest request = requestCaptor.getValue();
        assertThat(request.action()).isEqualTo("UPDATE_USER");
        assertThat(request.entityName()).isEqualTo("User");
        assertThat(request.userId()).isEqualTo(userId);
        assertThat(request.createdFrom()).isEqualTo(createdFrom);
        assertThat(request.createdTo()).isEqualTo(createdTo);
    }
}
