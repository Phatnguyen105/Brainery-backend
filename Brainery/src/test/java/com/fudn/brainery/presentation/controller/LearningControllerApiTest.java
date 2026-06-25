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

import com.fudn.brainery.application.service.LearningService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.advice.GlobalExceptionHandler;
import com.fudn.brainery.presentation.request.LearningProgressRequest;
import com.fudn.brainery.presentation.response.CourseProgressResponse;
import com.fudn.brainery.presentation.response.LearningProgressResponse;
import java.math.BigDecimal;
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
class LearningControllerApiTest {

    @Mock
    private LearningService learningService;

    @Mock
    private MessageService messageService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LearningController controller = new LearningController(learningService);
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messageService))
                .setValidator(validator)
                .build();
    }

    @Test
    void updateProgressReturnsProgressResponse() throws Exception {
        UUID lessonId = UUID.randomUUID();
        LearningProgressRequest request = new LearningProgressRequest(120, 90, BigDecimal.valueOf(60), false);
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(learningService.updateLessonProgress(eq("student@brainery.test"), eq(lessonId), any(LearningProgressRequest.class)))
                .thenReturn(LearningProgressResponse.fromRequest(lessonId, request));

        mockMvc.perform(post("/api/me/lessons/{lessonId}/progress", lessonId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "watchedSeconds": 120,
                                  "lastPositionSeconds": 90,
                                  "completedPercent": 60,
                                  "isCompleted": false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.targetId").value(lessonId.toString()))
                .andExpect(jsonPath("$.data.watchedSeconds").value(120))
                .andExpect(jsonPath("$.data.completedPercent").value(60));

        verify(learningService).updateLessonProgress(eq("student@brainery.test"), eq(lessonId), any(LearningProgressRequest.class));
    }

    @Test
    void updateProgressReturnsBadRequestForInvalidBody() throws Exception {
        UUID lessonId = UUID.randomUUID();
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mockMvc.perform(post("/api/me/lessons/{lessonId}/progress", lessonId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "lastPositionSeconds": -1,
                                  "completedPercent": 101
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.data[?(@.field == 'watchedSeconds')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'lastPositionSeconds')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'completedPercent')]").exists());

        verify(learningService, never()).updateLessonProgress(any(), any(), any());
    }

    @Test
    void courseProgressReturnsNotFoundWhenCourseIsMissing() throws Exception {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Course not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(learningService.findCourseProgress("student@brainery.test", courseId)).thenThrow(exception);

        mockMvc.perform(get("/api/me/courses/{courseId}/progress", courseId)
                        .principal(principal("student@brainery.test")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Course not found"));
    }

    @Test
    void completeLessonReturnsCompletedProgress() throws Exception {
        UUID lessonId = UUID.randomUUID();
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(learningService.completeLesson("student@brainery.test", lessonId)).thenReturn(LearningProgressResponse.completed(lessonId));

        mockMvc.perform(post("/api/me/lessons/{lessonId}/complete", lessonId)
                        .principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("SUCCESS"))
                .andExpect(jsonPath("$.data.targetId").value(lessonId.toString()))
                .andExpect(jsonPath("$.data.completed").value(true))
                .andExpect(jsonPath("$.data.completedPercent").value(100));
    }

    private Principal principal(String name) {
        return () -> name;
    }
}
