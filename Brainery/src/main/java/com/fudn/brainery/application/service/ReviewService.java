package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.ReviewRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ReviewService {
    private final ReviewRepository repository;
    public ReviewService(ReviewRepository repository) { this.repository = repository; }
    public Page<ReviewResponse> findCourseReviews(UUID courseId, Pageable pageable) { return repository.findCourseReviews(courseId, pageable); }
    @Transactional public ReviewResponse createReview(String userEmail, UUID courseId, ReviewRequest request) { return repository.createReview(userEmail, courseId, request); }
    @Transactional public ReviewResponse updateReview(String userEmail, UUID reviewId, ReviewRequest request) { return repository.updateReview(userEmail, reviewId, request); }
    @Transactional public void deleteReview(String userEmail, UUID reviewId) { repository.deleteReview(userEmail, reviewId); }
}
