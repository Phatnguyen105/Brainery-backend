package com.fudn.brainery.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.application.service.CourseCatalogService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.LookupResponse;
import com.fudn.brainery.presentation.response.PageResponse;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CourseControllerTest {

    @Mock
    private CourseCatalogService courseCatalogService;

    @Mock
    private MessageService messageService;

    private CourseController controller;

    @BeforeEach
    void setUp() {
        controller = new CourseController(courseCatalogService);
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        when(messageService.getMessage("api.success")).thenReturn("Success");
    }

    @Test
    void searchCoursesWrapsPagedResultAndPassesFiltersToService() {
        UUID categoryId = UUID.randomUUID();
        UUID tagId = UUID.randomUUID();
        Pageable pageable = PageRequest.of(1, 2);
        CourseSummaryResponse course = new CourseSummaryResponse(
                UUID.randomUUID(),
                "Java Basics",
                "java-basics",
                "BEGINNER",
                BigDecimal.TEN,
                "https://example.com/java.png",
                "Instructor",
                BigDecimal.valueOf(4.8),
                12L,
                true
        );
        when(courseCatalogService.searchPublishedCourses(org.mockito.ArgumentMatchers.any(), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(course), pageable, 3));

        ResponseEntity<ApiResponse<PageResponse<CourseSummaryResponse>>> response = controller.searchCourses(
                "java",
                categoryId,
                tagId,
                "BEGINNER",
                BigDecimal.ZERO,
                BigDecimal.valueOf(100),
                "price,asc",
                pageable
        );

        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).isEqualTo("Success");
        assertThat(response.getBody().getData().getContent()).containsExactly(course);
        assertThat(response.getBody().getData().getPage()).isEqualTo(1);
        assertThat(response.getBody().getData().getSize()).isEqualTo(2);
        assertThat(response.getBody().getData().getTotalElements()).isEqualTo(3);

        ArgumentCaptor<CourseSearchRequest> requestCaptor = ArgumentCaptor.forClass(CourseSearchRequest.class);
        verify(courseCatalogService).searchPublishedCourses(requestCaptor.capture(), eq(pageable));
        CourseSearchRequest request = requestCaptor.getValue();
        assertThat(request.keyword()).isEqualTo("java");
        assertThat(request.categoryId()).isEqualTo(categoryId);
        assertThat(request.tagId()).isEqualTo(tagId);
        assertThat(request.level()).isEqualTo("BEGINNER");
        assertThat(request.minPrice()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(request.maxPrice()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(request.status()).isNull();
        assertThat(request.instructorId()).isNull();
        assertThat(request.sort()).isEqualTo("price,asc");
    }

    @Test
    void categoriesWrapsLookupResponses() {
        LookupResponse category = new LookupResponse(UUID.randomUUID(), "Programming", "programming");
        when(courseCatalogService.findCategories()).thenReturn(List.of(category));

        ResponseEntity<ApiResponse<List<LookupResponse>>> response = controller.categories();

        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getCode()).isEqualTo("SUCCESS");
        assertThat(response.getBody().getMessage()).isEqualTo("Success");
        assertThat(response.getBody().getData()).containsExactly(category);
        verify(courseCatalogService).findCategories();
    }
}
