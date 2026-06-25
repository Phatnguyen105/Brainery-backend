package com.fudn.brainery.application.service;

import com.fudn.brainery.domain.repository.AdminCourseRepository;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.request.CourseUpdateRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCourseService {

    private final AdminCourseRepository repository;
    private final AuditLogService auditLogService;

    public AdminCourseService(AdminCourseRepository repository, AuditLogService auditLogService) {
        this.repository = repository;
        this.auditLogService = auditLogService;
    }

    @Transactional
    public CourseDetailResponse createAdminCourse(String actorEmail, CourseCreateRequest request) {
        CourseDetailResponse response = repository.createAdminCourse(request);
        auditLogService.record(actorEmail, null, "COURSE_CREATE", "Course", response.id().toString(), "Admin created course");
        return response;
    }

    @Transactional
    public CourseDetailResponse updateAdminCourse(String actorEmail, UUID courseId, CourseUpdateRequest request) {
        CourseDetailResponse response = repository.updateAdminCourse(courseId, request);
        auditLogService.record(actorEmail, null, "COURSE_UPDATE", "Course", courseId.toString(), "Admin updated course");
        return response;
    }

    @Transactional
    public void deleteAdminCourse(String actorEmail, UUID courseId) {
        repository.archiveCourse(courseId);
        auditLogService.record(actorEmail, null, "COURSE_DELETE", "Course", courseId.toString(), "Admin deleted or archived course");
    }

    @Transactional
    public CourseDetailResponse publishCourse(String actorEmail, UUID courseId) {
        CourseDetailResponse response = repository.changeCourseStatus(courseId, "PUBLISHED");
        auditLogService.record(actorEmail, null, "COURSE_PUBLISH", "Course", courseId.toString(), "Admin published course");
        return response;
    }

    @Transactional
    public CourseDetailResponse archiveCourse(String actorEmail, UUID courseId) {
        CourseDetailResponse response = repository.changeCourseStatus(courseId, "ARCHIVED");
        auditLogService.record(actorEmail, null, "COURSE_ARCHIVE", "Course", courseId.toString(), "Admin archived course");
        return response;
    }

    public Page<CourseSummaryResponse> searchAdminCourses(CourseSearchRequest request, Pageable pageable) {
        return repository.searchAdminCourses(request, pageable);
    }
}