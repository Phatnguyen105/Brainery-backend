package com.fudn.brainery.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.domain.repository.AuditLogRepository;
import com.fudn.brainery.infrastructure.persistence.entity.AuditLogEntity;
import com.fudn.brainery.presentation.request.AuditLogSearchRequest;
import com.fudn.brainery.presentation.response.AuditLogResponse;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository repository;

    @InjectMocks
    private AuditLogService service;

    @Test
    void findAuditLogsDelegatesToRepository() {
        AuditLogSearchRequest request = new AuditLogSearchRequest("SEED_DATA", "AuditLog", null, null, null);
        PageRequest pageable = PageRequest.of(0, 20);
        Page<AuditLogResponse> page = new PageImpl<>(List.of(new AuditLogResponse(
                UUID.randomUUID(),
                null,
                "SYSTEM",
                "SEED_DATA",
                "AuditLog",
                "V9",
                "Seed audit log for API testing",
                null,
                null,
                LocalDateTime.of(2026, 6, 3, 0, 0)
        )));
        when(repository.findAuditLogs(request, pageable)).thenReturn(page);

        Page<AuditLogResponse> result = service.findAuditLogs(request, pageable);

        assertThat(result).isSameAs(page);
        verify(repository).findAuditLogs(request, pageable);
    }

    @Test
    void recordSavesAuditLogWithActorAndUserId() {
        UUID userId = UUID.randomUUID();

        service.record("admin@brainery.test", userId, "UPDATE_USER", "User", userId.toString(), "Updated user");

        ArgumentCaptor<AuditLogEntity> captor = ArgumentCaptor.forClass(AuditLogEntity.class);
        verify(repository).save(captor.capture());
        AuditLogEntity saved = captor.getValue();
        assertThat(saved.getActorEmail()).isEqualTo("admin@brainery.test");
        assertThat(saved.getUserId()).isEqualTo(userId.toString());
        assertThat(saved.getAction()).isEqualTo("UPDATE_USER");
        assertThat(saved.getEntityName()).isEqualTo("User");
        assertThat(saved.getEntityId()).isEqualTo(userId.toString());
        assertThat(saved.getDescription()).isEqualTo("Updated user");
    }

    @Test
    void recordSystemSavesSystemAuditLogWithoutUserId() {
        service.recordSystem("SEED_DATA", "AuditLog", "V9", "Seed audit log for API testing");

        ArgumentCaptor<AuditLogEntity> captor = ArgumentCaptor.forClass(AuditLogEntity.class);
        verify(repository).save(captor.capture());
        AuditLogEntity saved = captor.getValue();
        assertThat(saved.getActorEmail()).isEqualTo("SYSTEM");
        assertThat(saved.getUserId()).isNull();
        assertThat(saved.getAction()).isEqualTo("SEED_DATA");
        assertThat(saved.getEntityName()).isEqualTo("AuditLog");
        assertThat(saved.getEntityId()).isEqualTo("V9");
        assertThat(saved.getDescription()).isEqualTo("Seed audit log for API testing");
    }
}
