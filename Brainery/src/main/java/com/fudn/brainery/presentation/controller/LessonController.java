package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.LessonService;
import com.fudn.brainery.presentation.request.LessonRequest;
import com.fudn.brainery.presentation.request.ReorderRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.LessonResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Lesson APIs for instructor management and learner lesson access.
 */
@RestController
@RequestMapping("/api")
public class LessonController extends BaseController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping("/instructor/sections/{sectionId}/lessons")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<LessonResponse>> create(Principal principal, @PathVariable UUID sectionId, @Valid @RequestBody LessonRequest request) {
        return created(lessonService.createLesson(principal.getName(), sectionId, request));
    }

    @PutMapping("/instructor/lessons/{lessonId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<LessonResponse>> update(Principal principal, @PathVariable UUID lessonId, @Valid @RequestBody LessonRequest request) {
        return ok(lessonService.updateLesson(principal.getName(), lessonId, request));
    }

    @DeleteMapping("/instructor/lessons/{lessonId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID lessonId) {
        lessonService.deleteLesson(principal.getName(), lessonId);
        return ok(null);
    }

    @PatchMapping("/instructor/sections/{sectionId}/lessons/reorder")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> reorder(Principal principal, @PathVariable UUID sectionId, @Valid @RequestBody ReorderRequest request) {
        lessonService.reorderLessons(principal.getName(), sectionId, request);
        return ok(null);
    }

    @GetMapping("/lessons/{lessonId}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<LessonResponse>> findLesson(Principal principal, @PathVariable UUID lessonId) {
        return ok(lessonService.findLesson(principal.getName(), lessonId));
    }
}
