package com.fudn.brainery.application.service;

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
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Applies direct-enrollment rules without accessing JPA repositories directly.
 */
@Service
public class EnrollmentService {

    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final MessageService messageService;

    public EnrollmentService(
            UserRepository userRepository,
            CourseRepository courseRepository,
            EnrollmentRepository enrollmentRepository,
            MessageService messageService
    ) {
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.messageService = messageService;
    }

    /**
     * Grants lesson access for a published free course.
     * Paid courses must use checkout so payment success creates the enrollment.
     */
    @Transactional
    public EnrollmentResponse enroll(String authenticatedEmail, EnrollCourseRequest request) {
        UserEntity user = userRepository.findByEmailWithRoles(authenticatedEmail)
                .orElseThrow(() -> new NotFoundException(messageService, "not_found.authenticated_user"));
        UUID userId = parseUserId(user.getId());

        CourseEnrollmentInfo course = courseRepository.findEnrollmentInfoById(request.getCourseId())
                .orElseThrow(() -> new NotFoundException(messageService, "not_found.course"));
        if (!course.isPublished()) {
            throw new BadRequestException(messageService, "bad_request.course_unpublished");
        }
        if (!course.isFree()) {
            throw new BadRequestException(messageService, "bad_request.checkout_required");
        }
        if (enrollmentRepository.findByUserIdAndCourseId(userId, course.getId()).isPresent()) {
            throw new DuplicateResourceException(messageService, "duplicate.enrollment");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setId(UUID.randomUUID());
        enrollment.setUserId(userId);
        enrollment.setCourseId(course.getId());
        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setProgress(BigDecimal.ZERO);
        enrollment.setEnrolledAt(LocalDateTime.now());

        return toResponse(enrollmentRepository.save(enrollment));
    }

    /**
     * Converts the existing authentication user identifier into the platform UUID type.
     */
    private UUID parseUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new BadRequestException(messageService, "bad_request.user_id_invalid");
        }
        try {
            return UUID.fromString(userId);
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException(messageService, "bad_request.user_id_invalid");
        }
    }

    /**
     * Maps the persisted enrollment into the public API response.
     */
    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getUserId(),
                enrollment.getCourseId(),
                enrollment.getStatus(),
                enrollment.getProgress(),
                enrollment.getEnrolledAt()
        );
    }
}
