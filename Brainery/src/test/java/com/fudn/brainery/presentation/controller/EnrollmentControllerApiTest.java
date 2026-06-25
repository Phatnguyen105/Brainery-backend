package com.fudn.brainery.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.application.usecase.EnrollInCourseUseCase;
import com.fudn.brainery.domain.enumtype.EnrollmentStatus;
import com.fudn.brainery.domain.exception.BadRequestException;
import com.fudn.brainery.domain.exception.DuplicateResourceException;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.advice.GlobalExceptionHandler;
import com.fudn.brainery.presentation.request.EnrollCourseRequest;
import com.fudn.brainery.presentation.response.EnrollmentResponse;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDateTime;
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
class EnrollmentControllerApiTest {

    @Mock
    private EnrollInCourseUseCase enrollInCourseUseCase;

    @Mock
    private MessageService messageService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        EnrollmentController controller = new EnrollmentController(enrollInCourseUseCase);
        ReflectionTestUtils.setField(controller, "messageService", messageService);
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();
        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messageService))
                .setValidator(validator)
                .build();
    }

    @Test
    void enrollReturnsCreatedEnrollment() throws Exception {
        UUID enrollmentId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(enrollInCourseUseCase.execute(eq("student@brainery.test"), any(EnrollCourseRequest.class)))
                .thenReturn(new EnrollmentResponse(enrollmentId, userId, courseId, EnrollmentStatus.ACTIVE, BigDecimal.ZERO, LocalDateTime.now()));

        mockMvc.perform(post("/api/enrollments")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": "%s"
                                }
                                """.formatted(courseId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CREATED"))
                .andExpect(jsonPath("$.data.id").value(enrollmentId.toString()))
                .andExpect(jsonPath("$.data.userId").value(userId.toString()))
                .andExpect(jsonPath("$.data.courseId").value(courseId.toString()))
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        verify(enrollInCourseUseCase).execute(eq("student@brainery.test"), any(EnrollCourseRequest.class));
    }

    @Test
    void enrollReturnsBadRequestWhenCourseIdMissing() throws Exception {
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mockMvc.perform(post("/api/enrollments")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.data[?(@.field == 'courseId')]").exists());

        verify(enrollInCourseUseCase, never()).execute(any(), any());
    }

    @Test
    void enrollReturnsConflictWhenEnrollmentAlreadyExists() throws Exception {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("duplicate.enrollment")).thenReturn("User is already enrolled in this course");
        DuplicateResourceException exception = new DuplicateResourceException(messageService, "duplicate.enrollment");
        when(enrollInCourseUseCase.execute(eq("student@brainery.test"), any(EnrollCourseRequest.class))).thenThrow(exception);

        mockMvc.perform(post("/api/enrollments")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": "%s"
                                }
                                """.formatted(courseId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("DUPLICATE_RESOURCE"))
                .andExpect(jsonPath("$.message").value("User is already enrolled in this course"));
    }

    @Test
    void enrollReturnsBadRequestForPaidCourseBusinessRule() throws Exception {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("bad_request.checkout_required")).thenReturn("Paid courses must be enrolled through checkout");
        BadRequestException exception = new BadRequestException(messageService, "bad_request.checkout_required");
        when(enrollInCourseUseCase.execute(eq("student@brainery.test"), any(EnrollCourseRequest.class))).thenThrow(exception);

        mockMvc.perform(post("/api/enrollments")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": "%s"
                                }
                                """.formatted(courseId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Paid courses must be enrolled through checkout"));
    }

    @Test
    void enrollReturnsNotFoundWhenCourseDoesNotExist() throws Exception {
        UUID courseId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Course not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(enrollInCourseUseCase.execute(eq("student@brainery.test"), any(EnrollCourseRequest.class))).thenThrow(exception);

        mockMvc.perform(post("/api/enrollments")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "courseId": "%s"
                                }
                                """.formatted(courseId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"))
                .andExpect(jsonPath("$.message").value("Course not found"));
    }

    private Principal principal(String name) {
        return () -> name;
    }
}
