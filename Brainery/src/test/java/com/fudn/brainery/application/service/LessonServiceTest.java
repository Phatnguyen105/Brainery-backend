package com.fudn.brainery.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.domain.repository.LessonRepository;
import com.fudn.brainery.presentation.request.LessonRequest;
import com.fudn.brainery.presentation.response.LessonResponse;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class LessonServiceTest {

    @Mock
    private LessonRepository repository;

    @Mock
    private MessageService messageService;

    @InjectMocks
    private LessonService service;

    @Test
    void createLessonDelegatesToRepository() {
        UUID sectionId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        LessonRequest request = new LessonRequest("Intro", null, null, null, "Content", 1, "TEXT", null, true, null);
        LessonResponse response = LessonResponse.fromRequest(lessonId, sectionId, request, true);
        when(repository.createLesson("instructor@brainery.test", sectionId, request)).thenReturn(response);

        assertThat(service.createLesson("instructor@brainery.test", sectionId, request)).isSameAs(response);
        verify(repository).createLesson("instructor@brainery.test", sectionId, request);
    }

    @Test
    void findLessonPropagatesNotFoundFromRepository() {
        UUID lessonId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Lesson not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(repository.findLesson("student@brainery.test", lessonId)).thenThrow(exception);

        assertThatThrownBy(() -> service.findLesson("student@brainery.test", lessonId))
                .isSameAs(exception);
    }

    @Test
    void deleteLessonDelegatesToRepository() {
        UUID lessonId = UUID.randomUUID();

        service.deleteLesson("instructor@brainery.test", lessonId);

        verify(repository).deleteLesson("instructor@brainery.test", lessonId);
    }
}
