package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
public interface InstructorCourseRepository {
    default Page<CourseSummaryResponse> searchInstructorCourses(String instructorEmail, Pageable pageable) { return Page.empty(pageable); }
    default CourseDetailResponse createInstructorCourse(String instructorEmail, CourseCreateRequest request) { return CourseDetailResponse.fromRequest(UUID.randomUUID(), null, request); }
    default CourseDetailResponse updateInstructorCourse(String instructorEmail, UUID courseId, CourseUpdateRequest request) { return CourseDetailResponse.empty(courseId); }
    default void archiveInstructorCourse(String instructorEmail, UUID courseId) { }
}