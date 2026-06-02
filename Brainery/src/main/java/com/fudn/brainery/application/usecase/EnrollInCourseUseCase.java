package com.fudn.brainery.application.usecase;

import com.fudn.brainery.application.service.EnrollmentService;
import com.fudn.brainery.presentation.request.EnrollCourseRequest;
import com.fudn.brainery.presentation.response.EnrollmentResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

/**
 * Exposes the authenticated user's direct course enrollment application action.
 */
@Service
public class EnrollInCourseUseCase {

    private final EnrollmentService enrollmentService;

    public EnrollInCourseUseCase(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    /**
     * Delegates a validated enrollment request to the business service.
     */
    @PreAuthorize("isAuthenticated()")
    public EnrollmentResponse execute(String authenticatedEmail, EnrollCourseRequest request) {
        return enrollmentService.enroll(authenticatedEmail, request);
    }
}
