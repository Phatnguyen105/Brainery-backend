package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.AdminCourseService;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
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
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/courses")
@PreAuthorize("hasRole('ADMIN')")
public class AdminCourseController extends BaseController {

    private final AdminCourseService adminCourseService;

    public AdminCourseController(AdminCourseService adminCourseService) {
        this.adminCourseService = adminCourseService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<CourseDetailResponse>> create(Principal principal, @Valid @RequestBody CourseCreateRequest request) {
        return created(adminCourseService.createAdminCourse(principal.getName(), request));
    }

    @PutMapping("/{courseId}")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> update(Principal principal, @PathVariable UUID courseId, @Valid @RequestBody CourseUpdateRequest request) {
        return ok(adminCourseService.updateAdminCourse(principal.getName(), courseId, request));
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID courseId) {
        adminCourseService.deleteAdminCourse(principal.getName(), courseId);
        return ok(null);
    }

    @PatchMapping("/{courseId}/publish")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> publish(Principal principal, @PathVariable UUID courseId) {
        return ok(adminCourseService.publishCourse(principal.getName(), courseId));
    }

    @PatchMapping("/{courseId}/archive")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> archive(Principal principal, @PathVariable UUID courseId) {
        return ok(adminCourseService.archiveCourse(principal.getName(), courseId));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<CourseSummaryResponse>>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID instructorId,
            @RequestParam(required = false) String keyword,
            Pageable pageable
    ) {
        CourseSearchRequest request = new CourseSearchRequest(keyword, categoryId, null, null, null, null, status, instructorId, null);
        return ok(PageResponse.from(adminCourseService.searchAdminCourses(request, pageable)));
    }
}