package com.fudn.brainery.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.LearningRepository;
import com.fudn.brainery.presentation.request.LearningProgressRequest;
import com.fudn.brainery.presentation.response.LearningProgressResponse;
import com.fudn.brainery.presentation.response.CourseProgressResponse;
import java.math.BigDecimal;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LearningServiceTest {

    @Mock
    private LearningRepository repository;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private LearningService service;

    @Test
    void updateLessonProgressDelegatesToRepository() {
        UUID lessonId = UUID.randomUUID();
        LearningProgressRequest request = new LearningProgressRequest(120, 90, BigDecimal.valueOf(60), false);
        LearningProgressResponse response = LearningProgressResponse.fromRequest(lessonId, request);
        when(repository.updateLessonProgress("student@brainery.test", lessonId, request)).thenReturn(response);

        assertThat(service.updateLessonProgress("student@brainery.test", lessonId, request)).isSameAs(response);
        verify(repository).updateLessonProgress("student@brainery.test", lessonId, request);
    }

    @Test
    void completeLessonDelegatesToRepository() {
        UUID lessonId = UUID.randomUUID();
        LearningProgressResponse response = LearningProgressResponse.completed(lessonId);
        when(repository.completeLesson("student@brainery.test", lessonId)).thenReturn(response);

        assertThat(service.completeLesson("student@brainery.test", lessonId)).isSameAs(response);
        verify(repository).completeLesson("student@brainery.test", lessonId);
    }

    @Test
    void findCourseProgressPropagatesNotFoundFromRepository() {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Course not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(repository.findCourseProgress("student@brainery.test", courseId)).thenThrow(exception);

        assertThatThrownBy(() -> service.findCourseProgress("student@brainery.test", courseId))
                .isSameAs(exception);
    }
}
