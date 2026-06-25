package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.InstructorCourseRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class InstructorCourseService {
    private final InstructorCourseRepository repository;
    public InstructorCourseService(InstructorCourseRepository repository) { this.repository = repository; }
    public Page<CourseSummaryResponse> searchInstructorCourses(String instructorEmail, Pageable pageable) { return repository.searchInstructorCourses(instructorEmail, pageable); }
    @Transactional public CourseDetailResponse createInstructorCourse(String instructorEmail, CourseCreateRequest request) { return repository.createInstructorCourse(instructorEmail, request); }
    @Transactional public CourseDetailResponse updateInstructorCourse(String instructorEmail, UUID courseId, CourseUpdateRequest request) { return repository.updateInstructorCourse(instructorEmail, courseId, request); }
    @Transactional public void deleteInstructorCourse(String instructorEmail, UUID courseId) { repository.archiveInstructorCourse(instructorEmail, courseId); }
}