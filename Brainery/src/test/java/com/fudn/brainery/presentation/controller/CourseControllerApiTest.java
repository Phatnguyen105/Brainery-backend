package com.fudn.brainery.presentation.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.fudn.brainery.application.service.CourseCatalogService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.advice.GlobalExceptionHandler;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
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
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;

@ExtendWith(MockitoExtension.class)
class CourseControllerApiTest {

    @Mock
    private CourseCatalogService courseCatalogService;

    @Mock
    private MessageService messageService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CourseController controller = new CourseController(courseCatalogService);
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messageService))
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .build();
    }

    @Test
    void searchCoursesReturnsPagedCoursesAndPassesFilters() throws Exception {
        UUID courseId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        UUID tagId = UUID.randomUUID();
        CourseSummaryResponse course = new CourseSummaryResponse(
                courseId,
                "Java Basics",
                "java-basics",
                "BEGINNER",
                BigDecimal.TEN,
                null,
                "Instructor",
                BigDecimal.valueOf(4.5),
                8L,
                true
        );
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(courseCatalogService.searchPublishedCourses(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(new PageImpl<>(List.of(course)));

        mockMvc.perform(get("/api/courses")
                        .param("keyword", "java")
                        .param("categoryId", categoryId.toString())
                        .param("tagId", tagId.toString())
                        .param("level", "BEGINNER")
                        .param("minPrice", "0")
                        .param("maxPrice", "100")
                        .param("sort", "price,asc")
                        .param("page", "0")
                        .param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.message").value("Success"))
                .andExpect(jsonPath("$.data.content[0].id").value(courseId.toString()))
                .andExpect(jsonPath("$.data.content[0].title").value("Java Basics"))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        ArgumentCaptor<CourseSearchRequest> requestCaptor = ArgumentCaptor.forClass(CourseSearchRequest.class);
        verify(courseCatalogService).searchPublishedCourses(requestCaptor.capture(), org.mockito.ArgumentMatchers.any(Pageable.class));
        CourseSearchRequest request = requestCaptor.getValue();
        assertThat(request.keyword()).isEqualTo("java");
        assertThat(request.categoryId()).isEqualTo(categoryId);
        assertThat(request.tagId()).isEqualTo(tagId);
        assertThat(request.level()).isEqualTo("BEGINNER");
        assertThat(request.minPrice()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(request.maxPrice()).isEqualByComparingTo(BigDecimal.valueOf(100));
        assertThat(request.sort()).isEqualTo("price,asc");
    }

    @Test
    void findCourseReturnsCourseDetail() throws Exception {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(courseCatalogService.findCourseDetail(courseId)).thenReturn(CourseDetailResponse.empty(courseId, "PUBLISHED"));

        mockMvc.perform(get("/api/courses/{courseId}", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.id").value(courseId.toString()))
                .andExpect(jsonPath("$.data.status").value("PUBLISHED"));
    }

    @Test
    void findCourseReturnsNotFoundWhenServiceCannotFindCourse() throws Exception {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Course not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(courseCatalogService.findCourseDetail(courseId)).thenThrow(exception);

        mockMvc.perform(get("/api/courses/{courseId}", courseId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Course not found"));
    }
}
