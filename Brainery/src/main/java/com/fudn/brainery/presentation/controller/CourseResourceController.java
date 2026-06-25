package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CourseResourceService;
import com.fudn.brainery.presentation.request.CourseResourceRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseResourceResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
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
 * Resource APIs for course and lesson attachments.
 */
@RestController
@RequestMapping("/api")
public class CourseResourceController extends BaseController {

    private final CourseResourceService courseResourceService;

    public CourseResourceController(CourseResourceService courseResourceService) {
        this.courseResourceService = courseResourceService;
    }

    @PostMapping("/instructor/courses/{courseId}/resources")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseResourceResponse>> createCourseResource(Principal principal, @PathVariable UUID courseId, @Valid @RequestBody CourseResourceRequest request) {
        return created(courseResourceService.createCourseResource(principal.getName(), courseId, request));
    }

    @PostMapping("/instructor/lessons/{lessonId}/resources")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseResourceResponse>> createLessonResource(Principal principal, @PathVariable UUID lessonId, @Valid @RequestBody CourseResourceRequest request) {
        return created(courseResourceService.createLessonResource(principal.getName(), lessonId, request));
    }

    @GetMapping("/courses/{courseId}/resources")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CourseResourceResponse>>> courseResources(Principal principal, @PathVariable UUID courseId) {
        return ok(courseResourceService.findCourseResources(principal.getName(), courseId));
    }

    @GetMapping("/lessons/{lessonId}/resources")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<CourseResourceResponse>>> lessonResources(Principal principal, @PathVariable UUID lessonId) {
        return ok(courseResourceService.findLessonResources(principal.getName(), lessonId));
    }

    @PutMapping("/instructor/resources/{resourceId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CourseResourceResponse>> update(Principal principal, @PathVariable UUID resourceId, @Valid @RequestBody CourseResourceRequest request) {
        return ok(courseResourceService.updateResource(principal.getName(), resourceId, request));
    }

    @DeleteMapping("/instructor/resources/{resourceId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID resourceId) {
        courseResourceService.deleteResource(principal.getName(), resourceId);
        return ok(null);
    }
}
