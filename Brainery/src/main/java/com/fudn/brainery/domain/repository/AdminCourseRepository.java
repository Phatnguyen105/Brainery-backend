package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
public interface AdminCourseRepository {
    default CourseDetailResponse createAdminCourse(CourseCreateRequest request) { return CourseDetailResponse.fromRequest(UUID.randomUUID(), request.instructorId(), request); }
    default CourseDetailResponse updateAdminCourse(UUID courseId, CourseUpdateRequest request) { return CourseDetailResponse.empty(courseId); }
    default void archiveCourse(UUID courseId) { }
    default CourseDetailResponse changeCourseStatus(UUID courseId, String status) { return CourseDetailResponse.empty(courseId, status); }
    default Page<CourseSummaryResponse> searchAdminCourses(CourseSearchRequest request, Pageable pageable) { return Page.empty(pageable); }
}