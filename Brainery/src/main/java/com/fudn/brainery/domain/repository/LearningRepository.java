package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.LearningProgressRequest;
import com.fudn.brainery.presentation.response.*;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.data.domain.*;
public interface LearningRepository {
    default Page<CourseSummaryResponse> findMyEnrollments(String userEmail, Pageable pageable) { return Page.empty(pageable); }
    default EnrollmentStatusResponse findMyEnrollment(String userEmail, UUID courseId) { return EnrollmentStatusResponse.empty(courseId); }
    default LearningProgressResponse updateLessonProgress(String userEmail, UUID lessonId, LearningProgressRequest request) { return LearningProgressResponse.fromRequest(lessonId, request); }
    default CourseProgressResponse findCourseProgress(String userEmail, UUID courseId) { return new CourseProgressResponse(courseId, BigDecimal.ZERO, List.of(), List.of()); }
    default LearningProgressResponse completeLesson(String userEmail, UUID lessonId) { return LearningProgressResponse.completed(lessonId); }
}