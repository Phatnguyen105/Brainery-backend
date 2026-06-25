package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.AssignmentService;
import com.fudn.brainery.presentation.request.AssignmentRequest;
import com.fudn.brainery.presentation.request.AssignmentSubmissionRequest;
import com.fudn.brainery.presentation.request.GradeSubmissionRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.AssignmentResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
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
 * Assignment APIs for lesson assignment authoring, submission, and grading.
 */
@RestController
@RequestMapping("/api")
public class AssignmentController extends BaseController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping("/lessons/{lessonId}/assignments")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<AssignmentResponse>>> assignments(Principal principal, @PathVariable UUID lessonId) {
        return ok(assignmentService.findLessonAssignments(principal.getName(), lessonId));
    }

    @PostMapping("/instructor/lessons/{lessonId}/assignments")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> create(Principal principal, @PathVariable UUID lessonId, @Valid @RequestBody AssignmentRequest request) {
        return created(assignmentService.createAssignment(principal.getName(), lessonId, request));
    }

    @PutMapping("/instructor/assignments/{assignmentId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> update(Principal principal, @PathVariable UUID assignmentId, @Valid @RequestBody AssignmentRequest request) {
        return ok(assignmentService.updateAssignment(principal.getName(), assignmentId, request));
    }

    @DeleteMapping("/instructor/assignments/{assignmentId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID assignmentId) {
        assignmentService.deleteAssignment(principal.getName(), assignmentId);
        return ok(null);
    }

    @PostMapping("/me/assignments/{assignmentId}/submissions")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> submit(Principal principal, @PathVariable UUID assignmentId, @Valid @RequestBody AssignmentSubmissionRequest request) {
        return created(assignmentService.submitAssignment(principal.getName(), assignmentId, request));
    }

    @GetMapping("/instructor/assignments/{assignmentId}/submissions")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<PageResponse<AssignmentResponse>>> submissions(Principal principal, @PathVariable UUID assignmentId, Pageable pageable) {
        return ok(PageResponse.from(assignmentService.findAssignmentSubmissions(principal.getName(), assignmentId, pageable)));
    }

    @PatchMapping("/instructor/submissions/{submissionId}/grade")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<AssignmentResponse>> grade(Principal principal, @PathVariable UUID submissionId, @Valid @RequestBody GradeSubmissionRequest request) {
        return ok(assignmentService.gradeSubmission(principal.getName(), submissionId, request));
    }
}
