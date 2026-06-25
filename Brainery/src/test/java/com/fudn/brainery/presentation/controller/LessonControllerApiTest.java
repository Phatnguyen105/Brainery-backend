package com.fudn.brainery.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.fudn.brainery.application.service.LessonService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.advice.GlobalExceptionHandler;
import com.fudn.brainery.presentation.request.LessonRequest;
import com.fudn.brainery.presentation.response.LessonResponse;
import java.security.Principal;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

@ExtendWith(MockitoExtension.class)
class LessonControllerApiTest {

    @Mock
    private LessonService lessonService;

    @Mock
    private MessageService messageService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LessonController controller = new LessonController(lessonService);
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messageService))
                .setValidator(validator)
                .build();
    }

    @Test
    void createLessonReturnsCreatedLesson() throws Exception {
        UUID sectionId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        LessonRequest request = new LessonRequest("Intro", null, null, null, "Hello", 1, "TEXT", null, true, null);
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(lessonService.createLesson(eq("instructor@brainery.test"), eq(sectionId), any(LessonRequest.class)))
                .thenReturn(LessonResponse.fromRequest(lessonId, sectionId, request, true));

        mockMvc.perform(post("/api/instructor/sections/{sectionId}/lessons", sectionId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Intro",
                                  "content": "Hello",
                                  "sortOrder": 1,
                                  "lessonType": "TEXT",
                                  "isPreview": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CREATED"))
                .andExpect(jsonPath("$.data.id").value(lessonId.toString()))
                .andExpect(jsonPath("$.data.sectionId").value(sectionId.toString()))
                .andExpect(jsonPath("$.data.title").value("Intro"));

        verify(lessonService).createLesson(eq("instructor@brainery.test"), eq(sectionId), any(LessonRequest.class));
    }

    @Test
    void createLessonReturnsBadRequestWhenTitleMissing() throws Exception {
        UUID sectionId = UUID.randomUUID();
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mockMvc.perform(post("/api/instructor/sections/{sectionId}/lessons", sectionId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lessonType": "TEXT"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists());

        verify(lessonService, never()).createLesson(any(), any(), any());
    }

    @Test
    void findLessonReturnsNotFoundWhenLessonIsMissing() throws Exception {
        UUID lessonId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Lesson not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(lessonService.findLesson("student@brainery.test", lessonId)).thenThrow(exception);

        mockMvc.perform(get("/api/lessons/{lessonId}", lessonId)
                        .principal(principal("student@brainery.test")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Lesson not found"));
    }

    private Principal principal(String name) {
        return () -> name;
    }
}
