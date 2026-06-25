package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CourseSectionService;
import com.fudn.brainery.presentation.request.ReorderRequest;
import com.fudn.brainery.presentation.request.SectionRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseSectionResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Instructor section APIs for managing course curriculum order.
 */
@RestController
@RequestMapping("/api/instructor")
@PreAuthorize("hasRole('INSTRUCTOR')")
public class CourseSectionController extends BaseController {

    private final CourseSectionService courseSectionService;

    public CourseSectionController(CourseSectionService courseSectionService) {
        this.courseSectionService = courseSectionService;
    }

    @PostMapping("/courses/{courseId}/sections")
    public ResponseEntity<ApiResponse<CourseSectionResponse>> create(Principal principal, @PathVariable UUID courseId, @Valid @RequestBody SectionRequest request) {
        return created(courseSectionService.createSection(principal.getName(), courseId, request));
    }

    @PutMapping("/sections/{sectionId}")
    public ResponseEntity<ApiResponse<CourseSectionResponse>> update(Principal principal, @PathVariable UUID sectionId, @Valid @RequestBody SectionRequest request) {
        return ok(courseSectionService.updateSection(principal.getName(), sectionId, request));
    }

    @DeleteMapping("/sections/{sectionId}")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID sectionId) {
        courseSectionService.deleteSection(principal.getName(), sectionId);
        return ok(null);
    }

    @PatchMapping("/courses/{courseId}/sections/reorder")
    public ResponseEntity<ApiResponse<Void>> reorder(Principal principal, @PathVariable UUID courseId, @Valid @RequestBody ReorderRequest request) {
        courseSectionService.reorderSections(principal.getName(), courseId, request);
        return ok(null);
    }
}
