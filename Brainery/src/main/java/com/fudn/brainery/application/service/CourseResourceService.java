package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.CourseResourceRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CourseResourceService {
    private final CourseResourceRepository repository;
    public CourseResourceService(CourseResourceRepository repository) { this.repository = repository; }
    @Transactional public CourseResourceResponse createCourseResource(String instructorEmail, UUID courseId, CourseResourceRequest request) { return repository.createCourseResource(instructorEmail, courseId, request); }
    @Transactional public CourseResourceResponse createLessonResource(String instructorEmail, UUID lessonId, CourseResourceRequest request) { return repository.createLessonResource(instructorEmail, lessonId, request); }
    public List<CourseResourceResponse> findCourseResources(String userEmail, UUID courseId) { return repository.findCourseResources(userEmail, courseId); }
    public List<CourseResourceResponse> findLessonResources(String userEmail, UUID lessonId) { return repository.findLessonResources(userEmail, lessonId); }
    @Transactional public CourseResourceResponse updateResource(String instructorEmail, UUID resourceId, CourseResourceRequest request) { return repository.updateResource(instructorEmail, resourceId, request); }
    @Transactional public void deleteResource(String instructorEmail, UUID resourceId) { repository.deleteResource(instructorEmail, resourceId); }
}