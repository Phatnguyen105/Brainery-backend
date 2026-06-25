package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.InstructorCourseService;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.request.CourseUpdateRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Instructor course management APIs scoped to the authenticated instructor's own courses.
 */
@RestController
@RequestMapping("/api/instructor/courses")
@PreAuthorize("hasRole('INSTRUCTOR')")
public class InstructorCourseController extends BaseController {

    private final InstructorCourseService instructorCourseService;

    public InstructorCourseController(InstructorCourseService instructorCourseService) {
        this.instructorCourseService = instructorCourseService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseSummaryResponse>>> myCourses(Principal principal, Pageable pageable) {
        return ok(PageResponse.from(instructorCourseService.searchInstructorCourses(principal.getName(), pageable)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseDetailResponse>> create(Principal principal, @Valid @RequestBody CourseCreateRequest request) {
        return created(instructorCourseService.createInstructorCourse(principal.getName(), request));
    }

    @PutMapping("/{courseId}")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> update(
            Principal principal,
            @PathVariable UUID courseId,
            @Valid @RequestBody CourseUpdateRequest request
    ) {
        return ok(instructorCourseService.updateInstructorCourse(principal.getName(), courseId, request));
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID courseId) {
        instructorCourseService.deleteInstructorCourse(principal.getName(), courseId);
        return ok(null);
    }
}
