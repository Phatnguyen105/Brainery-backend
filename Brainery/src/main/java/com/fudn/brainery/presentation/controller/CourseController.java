package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.CourseCatalogService;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSectionResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.LookupResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Public course catalog APIs for browsing published courses, categories, and tags.
 */
@RestController
@RequestMapping("/api")
public class CourseController extends BaseController {

    private final CourseCatalogService courseCatalogService;

    public CourseController(CourseCatalogService courseCatalogService) {
        this.courseCatalogService = courseCatalogService;
    }

    @GetMapping("/courses")
    public ResponseEntity<ApiResponse<PageResponse<CourseSummaryResponse>>> searchCourses(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) UUID categoryId,
            @RequestParam(required = false) UUID tagId,
            @RequestParam(required = false) String level,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) String sort,
            Pageable pageable
    ) {
        CourseSearchRequest request = new CourseSearchRequest(keyword, categoryId, tagId, level, minPrice, maxPrice, null, null, sort);
        return ok(PageResponse.from(courseCatalogService.searchPublishedCourses(request, pageable)));
    }

    @GetMapping("/courses/{courseId}")
    public ResponseEntity<ApiResponse<CourseDetailResponse>> findCourse(@PathVariable UUID courseId) {
        return ok(courseCatalogService.findCourseDetail(courseId));
    }

    @GetMapping("/courses/featured")
    public ResponseEntity<ApiResponse<List<CourseSummaryResponse>>> featuredCourses() {
        return ok(courseCatalogService.findFeaturedCourses());
    }

    @GetMapping("/categories")
    public ResponseEntity<ApiResponse<List<LookupResponse>>> categories() {
        return ok(courseCatalogService.findCategories());
    }

    @GetMapping("/tags")
    public ResponseEntity<ApiResponse<List<LookupResponse>>> tags() {
        return ok(courseCatalogService.findTags());
    }

    @GetMapping("/courses/{courseId}/sections")
    public ResponseEntity<ApiResponse<List<CourseSectionResponse>>> sections(@PathVariable UUID courseId) {
        return ok(courseCatalogService.findCourseSections(courseId));
    }
}
