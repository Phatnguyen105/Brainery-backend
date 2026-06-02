package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.usecase.EnrollInCourseUseCase;
import com.fudn.brainery.presentation.request.EnrollCourseRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.EnrollmentResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Handles authenticated course enrollment requests from the mobile or web client.
 */
@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController extends BaseController {

    private final EnrollInCourseUseCase enrollInCourseUseCase;

    public EnrollmentController(EnrollInCourseUseCase enrollInCourseUseCase) {
        this.enrollInCourseUseCase = enrollInCourseUseCase;
    }

    /**
     * Enrolls the current user in a published free course and grants lesson access.
     */
    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enroll(
            Principal principal,
            @Valid @RequestBody EnrollCourseRequest request
    ) {
        return created(enrollInCourseUseCase.execute(principal.getName(), request));
    }
}
