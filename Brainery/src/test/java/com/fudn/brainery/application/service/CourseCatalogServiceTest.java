package com.fudn.brainery.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.CourseCatalogRepository;
import com.fudn.brainery.presentation.request.CourseSearchRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@ExtendWith(MockitoExtension.class)
class CourseCatalogServiceTest {

    @Mock
    private CourseCatalogRepository repository;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private CourseCatalogService service;

    @Test
    void searchPublishedCoursesDelegatesToRepository() {
        CourseSearchRequest request = new CourseSearchRequest("java", null, null, null, null, null, null, null, null);
        PageRequest pageable = PageRequest.of(0, 20);
        Page<CourseSummaryResponse> page = new PageImpl<>(List.of());
        when(repository.searchPublishedCourses(request, pageable)).thenReturn(page);

        assertThat(service.searchPublishedCourses(request, pageable)).isSameAs(page);
        verify(repository).searchPublishedCourses(request, pageable);
    }

    @Test
    void findCourseDetailPropagatesNotFound() {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Course not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(repository.findCourseDetail(courseId)).thenThrow(exception);

        assertThatThrownBy(() -> service.findCourseDetail(courseId))
                .isSameAs(exception);
    }

    @Test
    void findFeaturedCoursesDelegatesToRepository() {
        when(repository.findFeaturedCourses()).thenReturn(List.of());

        assertThat(service.findFeaturedCourses()).isEmpty();
        verify(repository).findFeaturedCourses();
    }
}
