package com.fudn.brainery.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.domain.enumtype.EnrollmentStatus;
import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.DuplicateResourceException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.model.CourseEnrollmentInfo;
import com.fudn.brainery.domain.model.Enrollment;
import com.fudn.brainery.domain.repository.CourseRepository;
import com.fudn.brainery.domain.repository.EnrollmentRepository;
import com.fudn.brainery.domain.repository.UserRepository;
import com.fudn.brainery.infrastructure.persistence.entity.UserEntity;
import com.fudn.brainery.presentation.request.EnrollCourseRequest;
import com.fudn.brainery.presentation.response.EnrollmentResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private MessageService messageService;

    private EnrollmentService service;

    @BeforeEach
    void setUp() {
        service = new EnrollmentService(userRepository, courseRepository, enrollmentRepository, messageService);
    }

    @Test
    void enrollCreatesActiveEnrollmentForPublishedFreeCourse() {
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        EnrollCourseRequest request = request(courseId);
        when(userRepository.findByEmailWithRoles("student@brainery.test")).thenReturn(Optional.of(user(userId.toString())));
        when(courseRepository.findEnrollmentInfoById(courseId)).thenReturn(Optional.of(course(courseId, true, BigDecimal.ZERO)));
        when(enrollmentRepository.findByUserIdAndCourseId(userId, courseId)).thenReturn(Optional.empty());
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(invocation -> {
            Enrollment enrollment = invocation.getArgument(0);
            enrollment.setEnrolledAt(LocalDateTime.of(2026, 6, 3, 9, 0));
            return enrollment;
        });

        EnrollmentResponse response = service.enroll("student@brainery.test", request);

        assertThat(response.getUserId()).isEqualTo(userId);
        assertThat(response.getCourseId()).isEqualTo(courseId);
        assertThat(response.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(response.getProgress()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(response.getId()).isNotNull();

        ArgumentCaptor<Enrollment> enrollmentCaptor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(enrollmentCaptor.capture());
        Enrollment saved = enrollmentCaptor.getValue();
        assertThat(saved.getUserId()).isEqualTo(userId);
        assertThat(saved.getCourseId()).isEqualTo(courseId);
        assertThat(saved.getStatus()).isEqualTo(EnrollmentStatus.ACTIVE);
        assertThat(saved.getProgress()).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    void enrollFailsWhenAuthenticatedUserIsMissing() {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.authenticated_user")).thenReturn("Authenticated user not found");
        when(userRepository.findByEmailWithRoles("missing@brainery.test")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll("missing@brainery.test", request(courseId)))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Authenticated user not found");

        verify(courseRepository, never()).findEnrollmentInfoById(any());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollFailsWhenAuthenticatedUserIdIsInvalid() {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("bad_request.user_id_invalid")).thenReturn("Authenticated user ID is not a valid UUID");
        when(userRepository.findByEmailWithRoles("student@brainery.test")).thenReturn(Optional.of(user("not-a-uuid")));

        assertThatThrownBy(() -> service.enroll("student@brainery.test", request(courseId)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Authenticated user ID is not a valid UUID");

        verify(courseRepository, never()).findEnrollmentInfoById(any());
        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollFailsWhenCourseIsMissing() {
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Course not found");
        when(userRepository.findByEmailWithRoles("student@brainery.test")).thenReturn(Optional.of(user(userId.toString())));
        when(courseRepository.findEnrollmentInfoById(courseId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.enroll("student@brainery.test", request(courseId)))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Course not found");

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollFailsWhenCourseIsUnpublished() {
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("bad_request.course_unpublished")).thenReturn("Course is not published");
        when(userRepository.findByEmailWithRoles("student@brainery.test")).thenReturn(Optional.of(user(userId.toString())));
        when(courseRepository.findEnrollmentInfoById(courseId)).thenReturn(Optional.of(course(courseId, false, BigDecimal.ZERO)));

        assertThatThrownBy(() -> service.enroll("student@brainery.test", request(courseId)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Course is not published");

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollFailsWhenCourseRequiresCheckout() {
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("bad_request.checkout_required")).thenReturn("Paid courses must be enrolled through checkout");
        when(userRepository.findByEmailWithRoles("student@brainery.test")).thenReturn(Optional.of(user(userId.toString())));
        when(courseRepository.findEnrollmentInfoById(courseId)).thenReturn(Optional.of(course(courseId, true, BigDecimal.TEN)));

        assertThatThrownBy(() -> service.enroll("student@brainery.test", request(courseId)))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Paid courses must be enrolled through checkout");

        verify(enrollmentRepository, never()).save(any());
    }

    @Test
    void enrollFailsWhenEnrollmentAlreadyExists() {
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        Enrollment existing = new Enrollment();
        when(messageService.getMessage("duplicate.enrollment")).thenReturn("User is already enrolled in this course");
        when(userRepository.findByEmailWithRoles("student@brainery.test")).thenReturn(Optional.of(user(userId.toString())));
        when(courseRepository.findEnrollmentInfoById(courseId)).thenReturn(Optional.of(course(courseId, true, BigDecimal.ZERO)));
        when(enrollmentRepository.findByUserIdAndCourseId(userId, courseId)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.enroll("student@brainery.test", request(courseId)))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("User is already enrolled in this course");

        verify(enrollmentRepository, never()).save(any());
    }

    private EnrollCourseRequest request(UUID courseId) {
        EnrollCourseRequest request = new EnrollCourseRequest();
        request.setCourseId(courseId);
        return request;
    }

    private UserEntity user(String id) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setEmail("student@brainery.test");
        return user;
    }

    private CourseEnrollmentInfo course(UUID id, boolean published, BigDecimal price) {
        CourseEnrollmentInfo course = new CourseEnrollmentInfo();
        course.setId(id);
        course.setPublished(published);
        course.setPrice(price);
        return course;
    }
}
