package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.ReviewService;
import com.fudn.brainery.presentation.request.ReviewRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import com.fudn.brainery.presentation.response.ReviewResponse;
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
 * Review APIs with enrollment ownership enforced in the application layer.
 */
@RestController
@RequestMapping("/api")
public class ReviewController extends BaseController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/courses/{courseId}/reviews")
    public ResponseEntity<ApiResponse<PageResponse<ReviewResponse>>> reviews(@PathVariable UUID courseId, Pageable pageable) {
        return ok(PageResponse.from(reviewService.findCourseReviews(courseId, pageable)));
    }

    @PostMapping("/courses/{courseId}/reviews")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<ReviewResponse>> create(Principal principal, @PathVariable UUID courseId, @Valid @RequestBody ReviewRequest request) {
        return created(reviewService.createReview(principal.getName(), courseId, request));
    }

    @PutMapping("/reviews/{reviewId}")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<ReviewResponse>> update(Principal principal, @PathVariable UUID reviewId, @Valid @RequestBody ReviewRequest request) {
        return ok(reviewService.updateReview(principal.getName(), reviewId, request));
    }

    @DeleteMapping("/reviews/{reviewId}")
    @PreAuthorize("hasRole('STUDENT') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID reviewId) {
        reviewService.deleteReview(principal.getName(), reviewId);
        return ok(null);
    }
}
