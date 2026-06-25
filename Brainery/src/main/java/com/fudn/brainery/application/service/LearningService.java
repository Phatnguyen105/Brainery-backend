package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.LearningRepository;
import com.fudn.brainery.presentation.request.LearningProgressRequest;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class LearningService {
    private final LearningRepository repository;
    public LearningService(LearningRepository repository) { this.repository = repository; }
    public Page<CourseSummaryResponse> findMyEnrollments(String userEmail, Pageable pageable) { return repository.findMyEnrollments(userEmail, pageable); }
    public EnrollmentStatusResponse findMyEnrollment(String userEmail, UUID courseId) { return repository.findMyEnrollment(userEmail, courseId); }
    @Transactional public LearningProgressResponse updateLessonProgress(String userEmail, UUID lessonId, LearningProgressRequest request) { return repository.updateLessonProgress(userEmail, lessonId, request); }
    public LearningProgressResponse findCourseProgress(String userEmail, UUID courseId) { return repository.findCourseProgress(userEmail, courseId); }
    @Transactional public LearningProgressResponse completeLesson(String userEmail, UUID lessonId) { return repository.completeLesson(userEmail, lessonId); }
}