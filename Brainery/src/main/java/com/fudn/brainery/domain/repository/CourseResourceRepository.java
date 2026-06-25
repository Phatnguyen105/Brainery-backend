package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
public interface CourseResourceRepository {
    default CourseResourceResponse createCourseResource(String instructorEmail, UUID courseId, CourseResourceRequest request) { return CourseResourceResponse.fromRequest(UUID.randomUUID(), courseId, null, request); }
    default CourseResourceResponse createLessonResource(String instructorEmail, UUID lessonId, CourseResourceRequest request) { return CourseResourceResponse.fromRequest(UUID.randomUUID(), null, lessonId, request); }
    default List<CourseResourceResponse> findCourseResources(String userEmail, UUID courseId) { return List.of(); }
    default List<CourseResourceResponse> findLessonResources(String userEmail, UUID lessonId) { return List.of(); }
    default CourseResourceResponse updateResource(String instructorEmail, UUID resourceId, CourseResourceRequest request) { return CourseResourceResponse.fromRequest(resourceId, null, null, request); }
    default void deleteResource(String instructorEmail, UUID resourceId) { }
}