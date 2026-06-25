package com.fudn.brainery.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.AdminCourseRepository;
import com.fudn.brainery.domain.service.MessageResolver;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminCourseServiceTest {

    @Mock
    private AdminCourseRepository repository;

    @Mock
    private AuditLogService auditLogService;

    @Mock
    private MessageResolver messageResolver;

    @InjectMocks
    private AdminCourseService service;

    @Test
    void createAdminCourseCreatesCourseAndRecordsAuditLog() {
        UUID courseId = UUID.randomUUID();
        CourseCreateRequest request = createRequest();
        CourseDetailResponse createdCourse = CourseDetailResponse.fromRequest(courseId, request.instructorId(), request);
        when(repository.createAdminCourse(request)).thenReturn(createdCourse);

        CourseDetailResponse result = service.createAdminCourse("admin@brainery.test", request);

        assertThat(result).isEqualTo(createdCourse);
        verify(repository).createAdminCourse(request);
        verify(auditLogService).record(
                "admin@brainery.test",
                null,
                "COURSE_CREATE",
                "Course",
                courseId.toString(),
                "Admin created course"
        );
    }

    @Test
    void publishCourseChangesStatusAndRecordsAuditLog() {
        UUID courseId = UUID.randomUUID();
        CourseDetailResponse publishedCourse = CourseDetailResponse.empty(courseId, "PUBLISHED");
        when(repository.changeCourseStatus(courseId, "PUBLISHED")).thenReturn(publishedCourse);

        CourseDetailResponse result = service.publishCourse("admin@brainery.test", courseId);

        assertThat(result.status()).isEqualTo("PUBLISHED");
        verify(repository).changeCourseStatus(courseId, "PUBLISHED");
        verify(auditLogService).record(
                "admin@brainery.test",
                null,
                "COURSE_PUBLISH",
                "Course",
                courseId.toString(),
                "Admin published course"
        );
    }

    @Test
    void publishCourseDoesNotRecordAuditLogWhenRepositoryFails() {
        UUID courseId = UUID.randomUUID();
        when(messageResolver.getMessage("not_found.course")).thenReturn("Course not found");
        NotFoundException exception = new NotFoundException(messageResolver, "not_found.course");
        when(repository.changeCourseStatus(courseId, "PUBLISHED"))
                .thenThrow(exception);

        assertThatThrownBy(() -> service.publishCourse("admin@brainery.test", courseId))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Course not found");

        verify(auditLogService, never()).record(
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any(),
                org.mockito.ArgumentMatchers.any()
        );
    }

    private CourseCreateRequest createRequest() {
        return new CourseCreateRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Java Basics",
                "java-basics",
                "Learn Java",
                "BEGINNER",
                BigDecimal.TEN,
                "https://example.com/java.png",
                "https://example.com/preview.mp4",
                "DRAFT",
                false
        );
    }
}
