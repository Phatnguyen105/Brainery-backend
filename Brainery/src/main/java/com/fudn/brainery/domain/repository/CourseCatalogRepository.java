package com.fudn.brainery.domain.repository;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
public interface CourseCatalogRepository {
    default Page<CourseSummaryResponse> searchPublishedCourses(CourseSearchRequest request, Pageable pageable) { return Page.empty(pageable); }
    default CourseDetailResponse findCourseDetail(UUID courseId) { return CourseDetailResponse.empty(courseId); }
    default List<CourseSummaryResponse> findFeaturedCourses() { return List.of(); }
    default List<LookupResponse> findCategories() { return List.of(); }
    default List<LookupResponse> findTags() { return List.of(); }
    default List<CourseSectionResponse> findCourseSections(UUID courseId) { return List.of(); }
}