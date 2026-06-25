package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.LearningService;
import com.fudn.brainery.presentation.request.LearningProgressRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.EnrollmentStatusResponse;
import com.fudn.brainery.presentation.response.LearningProgressResponse;
import com.fudn.brainery.presentation.response.CourseProgressResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Learner enrollment and progress APIs scoped to the current user.
 */
@RestController
@RequestMapping("/api/me")
@PreAuthorize("hasAnyRole('STUDENT', 'INSTRUCTOR', 'ADMIN')")
public class LearningController extends BaseController {

    private final LearningService learningService;

    public LearningController(LearningService learningService) {
        this.learningService = learningService;
    }

    @GetMapping("/enrollments")
    public ResponseEntity<ApiResponse<PageResponse<CourseSummaryResponse>>> enrollments(Principal principal, Pageable pageable) {
        return ok(PageResponse.from(learningService.findMyEnrollments(principal.getName(), pageable)));
    }

    @GetMapping("/enrollments/{courseId}")
    public ResponseEntity<ApiResponse<EnrollmentStatusResponse>> enrollment(Principal principal, @PathVariable UUID courseId) {
        return ok(learningService.findMyEnrollment(principal.getName(), courseId));
    }

    @PostMapping("/lessons/{lessonId}/progress")
    public ResponseEntity<ApiResponse<LearningProgressResponse>> updateProgress(Principal principal, @PathVariable UUID lessonId, @Valid @RequestBody LearningProgressRequest request) {
        return ok(learningService.updateLessonProgress(principal.getName(), lessonId, request));
    }

    @GetMapping("/courses/{courseId}/progress")
    public ResponseEntity<ApiResponse<CourseProgressResponse>> courseProgress(Principal principal, @PathVariable UUID courseId) {
        return ok(learningService.findCourseProgress(principal.getName(), courseId));
    }

    @PostMapping("/lessons/{lessonId}/complete")
    public ResponseEntity<ApiResponse<LearningProgressResponse>> completeLesson(Principal principal, @PathVariable UUID lessonId) {
        return ok(learningService.completeLesson(principal.getName(), lessonId));
    }
}
