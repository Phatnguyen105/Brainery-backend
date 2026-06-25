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

import com.fudn.brainery.application.service.AdminCourseService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.presentation.advice.GlobalExceptionHandler;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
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
class AdminCourseControllerTest {

    @Mock
    private AdminCourseService adminCourseService;

    @Mock
    private MessageService messageService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AdminCourseController controller = new AdminCourseController(adminCourseService);
        ReflectionTestUtils.setField(controller, "messageService", messageService);

        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler(messageService))
                .setValidator(validator)
                .build();
    }

    @Test
    void createReturnsCreatedResponseForValidRequest() throws Exception {
        UUID courseId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        CourseDetailResponse response = CourseDetailResponse.fromRequest(
                courseId,
                null,
                new CourseCreateRequest(categoryId, null, "Java Basics", "java-basics", null, null, BigDecimal.ZERO, null, null, "DRAFT", false)
        );
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(adminCourseService.createAdminCourse(eq("admin@brainery.test"), any(CourseCreateRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/admin/courses")
                        .principal(principal("admin@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": "%s",
                                  "title": "Java Basics",
                                  "slug": "java-basics",
                                  "price": 0,
                                  "status": "DRAFT",
                                  "isFeatured": false
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("CREATED"))
                .andExpect(jsonPath("$.message").value("Created successfully"))
                .andExpect(jsonPath("$.data.id").value(courseId.toString()))
                .andExpect(jsonPath("$.data.categoryId").value(categoryId.toString()))
                .andExpect(jsonPath("$.data.title").value("Java Basics"));

        verify(adminCourseService).createAdminCourse(eq("admin@brainery.test"), any(CourseCreateRequest.class));
    }

    @Test
    void createReturnsBadRequestForInvalidBody() throws Exception {
        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");

        mockMvc.perform(post("/api/admin/courses")
                        .principal(principal("admin@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "price": -1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("BAD_REQUEST"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data[?(@.field == 'categoryId')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'slug')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'price')]").exists());

        verify(adminCourseService, never()).createAdminCourse(any(), any());
    }

    private Principal principal(String name) {
        return () -> name;
    }
}
