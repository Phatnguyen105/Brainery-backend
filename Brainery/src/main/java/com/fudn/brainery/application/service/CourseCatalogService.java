package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.CourseCatalogRepository;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
@Service
public class CourseCatalogService {
    private final CourseCatalogRepository repository;
    public CourseCatalogService(CourseCatalogRepository repository) { this.repository = repository; }
    public Page<CourseSummaryResponse> searchPublishedCourses(CourseSearchRequest request, Pageable pageable) { return repository.searchPublishedCourses(request, pageable); }
    public CourseDetailResponse findCourseDetail(UUID courseId) { return repository.findCourseDetail(courseId); }
    public List<CourseSummaryResponse> findFeaturedCourses() { return repository.findFeaturedCourses(); }
    public List<LookupResponse> findCategories() { return repository.findCategories(); }
    public List<LookupResponse> findTags() { return repository.findTags(); }
    public List<CourseSectionResponse> findCourseSections(UUID courseId) { return repository.findCourseSections(courseId); }
}