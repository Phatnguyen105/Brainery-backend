package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CommentService;
import com.fudn.brainery.presentation.request.CommentRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CommentResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import jakarta.validation.Valid;
import java.security.Principal;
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
 * Lesson comment APIs including replies and instructor pinning.
 */
@RestController
@RequestMapping("/api")
public class CommentController extends BaseController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/lessons/{lessonId}/comments")
    public ResponseEntity<ApiResponse<PageResponse<CommentResponse>>> comments(@PathVariable UUID lessonId, Pageable pageable) {
        return ok(PageResponse.from(commentService.findLessonComments(lessonId, pageable)));
    }

    @PostMapping("/lessons/{lessonId}/comments")
    @PreAuthorize("hasRole('STUDENT') or hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CommentResponse>> create(Principal principal, @PathVariable UUID lessonId, @Valid @RequestBody CommentRequest request) {
        return created(commentService.createComment(principal.getName(), lessonId, request));
    }

    @PutMapping("/comments/{commentId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CommentResponse>> update(Principal principal, @PathVariable UUID commentId, @Valid @RequestBody CommentRequest request) {
        return ok(commentService.updateComment(principal.getName(), commentId, request));
    }

    @DeleteMapping("/comments/{commentId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('INSTRUCTOR') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID commentId) {
        commentService.deleteComment(principal.getName(), commentId);
        return ok(null);
    }

    @PatchMapping("/instructor/comments/{commentId}/pin")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<CommentResponse>> pin(Principal principal, @PathVariable UUID commentId) {
        return ok(commentService.pinComment(principal.getName(), commentId));
    }
}
