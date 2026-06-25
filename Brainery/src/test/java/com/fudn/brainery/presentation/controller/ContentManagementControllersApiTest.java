package com.fudn.brainery.presentation.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fudn.brainery.application.service.AssignmentService;
import com.fudn.brainery.application.service.CourseResourceService;
import com.fudn.brainery.application.service.CourseSectionService;
import com.fudn.brainery.application.service.DownloadedLessonService;
import com.fudn.brainery.application.service.InstructorCourseService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.request.AssignmentRequest;
import com.fudn.brainery.presentation.request.AssignmentSubmissionRequest;
import com.fudn.brainery.presentation.request.CourseCreateRequest;
import com.fudn.brainery.presentation.request.CourseResourceRequest;
import com.fudn.brainery.presentation.request.DownloadedLessonRequest;
import com.fudn.brainery.presentation.request.GradeSubmissionRequest;
import com.fudn.brainery.presentation.request.ReorderRequest;
import com.fudn.brainery.presentation.request.SectionRequest;
import com.fudn.brainery.presentation.response.AssignmentResponse;
import com.fudn.brainery.presentation.response.CourseDetailResponse;
import com.fudn.brainery.presentation.response.CourseResourceResponse;
import com.fudn.brainery.presentation.response.CourseSectionResponse;
import com.fudn.brainery.presentation.response.CourseSummaryResponse;
import com.fudn.brainery.presentation.response.DownloadedLessonResponse;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@ExtendWith(MockitoExtension.class)
class ContentManagementControllersApiTest extends ControllerApiTestSupport {

    @Mock
    private AssignmentService assignmentService;
    @Mock
    private CourseResourceService courseResourceService;
    @Mock
    private CourseSectionService courseSectionService;
    @Mock
    private DownloadedLessonService downloadedLessonService;
    @Mock
    private InstructorCourseService instructorCourseService;
    @Mock
    private MessageService messageService;

    @Test
    void assignmentControllerCoversListCreateSubmitGradeAndValidation() throws Exception {
        MockMvc mvc = mockMvc(new AssignmentController(assignmentService), messageService);
        UUID lessonId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID submissionId = UUID.randomUUID();
        AssignmentRequest assignment = new AssignmentRequest("Homework", "Practice", null, 100);
        AssignmentSubmissionRequest submission = new AssignmentSubmissionRequest("https://example.com/file.pdf");
        GradeSubmissionRequest grade = new GradeSubmissionRequest(90, "Good");

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(assignmentService.findLessonAssignments("student@brainery.test", lessonId))
                .thenReturn(List.of(AssignmentResponse.fromRequest(assignmentId, lessonId, assignment)));
        when(assignmentService.createAssignment(eq("instructor@brainery.test"), eq(lessonId), any(AssignmentRequest.class)))
                .thenReturn(AssignmentResponse.fromRequest(assignmentId, lessonId, assignment));
        when(assignmentService.submitAssignment(eq("student@brainery.test"), eq(assignmentId), any(AssignmentSubmissionRequest.class)))
                .thenReturn(AssignmentResponse.submission(submissionId, assignmentId, "student@brainery.test", submission));
        when(assignmentService.gradeSubmission(eq("instructor@brainery.test"), eq(submissionId), any(GradeSubmissionRequest.class)))
                .thenReturn(AssignmentResponse.graded(submissionId, grade));
        when(assignmentService.findAssignmentSubmissions(eq("instructor@brainery.test"), eq(assignmentId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(AssignmentResponse.submission(submissionId, assignmentId, "student@brainery.test", submission))));

        mvc.perform(get("/api/lessons/{lessonId}/assignments", lessonId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("Homework"));
        mvc.perform(post("/api/instructor/lessons/{lessonId}/assignments", lessonId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Homework",
                                  "description": "Practice",
                                  "maxScore": 100
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(assignmentId.toString()));
        mvc.perform(post("/api/me/assignments/{assignmentId}/submissions", assignmentId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fileUrl\":\"https://example.com/file.pdf\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.userEmail").value("student@brainery.test"));
        mvc.perform(get("/api/instructor/assignments/{assignmentId}/submissions", assignmentId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].id").value(submissionId.toString()));
        mvc.perform(patch("/api/instructor/submissions/{submissionId}/grade", submissionId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"score\":90,\"feedback\":\"Good\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.score").value(90));

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/instructor/lessons/{lessonId}/assignments", lessonId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists());
    }

    @Test
    void courseResourceControllerCoversCreateUpdateFindDeleteValidationAndNotFound() throws Exception {
        MockMvc mvc = mockMvc(new CourseResourceController(courseResourceService), messageService);
        UUID courseId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        UUID resourceId = UUID.randomUUID();
        CourseResourceRequest request = new CourseResourceRequest("Slides", "SLIDE", "https://example.com/slides.pdf", 1024L, true);

        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(courseResourceService.createCourseResource(eq("instructor@brainery.test"), eq(courseId), any(CourseResourceRequest.class)))
                .thenReturn(CourseResourceResponse.fromRequest(resourceId, courseId, null, request));
        when(courseResourceService.findCourseResources("student@brainery.test", courseId))
                .thenReturn(List.of(CourseResourceResponse.fromRequest(resourceId, courseId, null, request)));
        when(courseResourceService.updateResource(eq("instructor@brainery.test"), eq(resourceId), any(CourseResourceRequest.class)))
                .thenReturn(CourseResourceResponse.fromRequest(resourceId, null, lessonId, request));

        mvc.perform(post("/api/instructor/courses/{courseId}/resources", courseId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Slides",
                                  "resourceType": "SLIDE",
                                  "resourceUrl": "https://example.com/slides.pdf",
                                  "fileSize": 1024,
                                  "isDownloadable": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Slides"));
        mvc.perform(get("/api/courses/{courseId}/resources", courseId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].id").value(resourceId.toString()));
        mvc.perform(put("/api/instructor/resources/{resourceId}", resourceId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Slides",
                                  "resourceType": "SLIDE",
                                  "resourceUrl": "https://example.com/slides.pdf"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.lessonId").value(lessonId.toString()));
        mvc.perform(delete("/api/instructor/resources/{resourceId}", resourceId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk());
        verify(courseResourceService).deleteResource("instructor@brainery.test", resourceId);

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/instructor/lessons/{lessonId}/resources", lessonId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'resourceType')]").exists());

        when(messageService.getMessage("not_found.course")).thenReturn("Resource not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(courseResourceService.findLessonResources("student@brainery.test", lessonId))
                .thenThrow(exception);
        mvc.perform(get("/api/lessons/{lessonId}/resources", lessonId).principal(principal("student@brainery.test")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void sectionControllerCoversCreateUpdateDeleteReorderAndValidation() throws Exception {
        MockMvc mvc = mockMvc(new CourseSectionController(courseSectionService), messageService);
        UUID courseId = UUID.randomUUID();
        UUID sectionId = UUID.randomUUID();
        SectionRequest request = new SectionRequest("Intro", 1);

        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(courseSectionService.createSection(eq("instructor@brainery.test"), eq(courseId), any(SectionRequest.class)))
                .thenReturn(CourseSectionResponse.fromRequest(sectionId, courseId, request));
        when(courseSectionService.updateSection(eq("instructor@brainery.test"), eq(sectionId), any(SectionRequest.class)))
                .thenReturn(CourseSectionResponse.fromRequest(sectionId, courseId, request));

        mvc.perform(post("/api/instructor/courses/{courseId}/sections", courseId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Intro\",\"sortOrder\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(sectionId.toString()));
        mvc.perform(put("/api/instructor/sections/{sectionId}", sectionId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Intro\",\"sortOrder\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Intro"));
        mvc.perform(patch("/api/instructor/courses/{courseId}/sections/reorder", courseId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "items": [
                                    { "id": "%s", "sortOrder": 1 }
                                  ]
                                }
                                """.formatted(sectionId)))
                .andExpect(status().isOk());
        mvc.perform(delete("/api/instructor/sections/{sectionId}", sectionId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk());
        verify(courseSectionService).reorderSections(eq("instructor@brainery.test"), eq(courseId), any(ReorderRequest.class));
        verify(courseSectionService).deleteSection("instructor@brainery.test", sectionId);

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(patch("/api/instructor/courses/{courseId}/sections/reorder", courseId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'items')]").exists());
    }

    @Test
    void downloadedLessonControllerCoversListCreateRemoveAndValidation() throws Exception {
        MockMvc mvc = mockMvc(new DownloadedLessonController(downloadedLessonService), messageService);
        UUID downloadId = UUID.randomUUID();
        UUID lessonId = UUID.randomUUID();
        DownloadedLessonRequest request = new DownloadedLessonRequest("phone-1", lessonId, LocalDateTime.of(2026, 7, 1, 0, 0), 1024L);

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(downloadedLessonService.findDownloadedLessons("student@brainery.test", "phone-1"))
                .thenReturn(List.of(DownloadedLessonResponse.fromRequest(downloadId, request)));
        when(downloadedLessonService.createDownloadedLesson(eq("student@brainery.test"), any(DownloadedLessonRequest.class)))
                .thenReturn(DownloadedLessonResponse.fromRequest(downloadId, request));
        when(downloadedLessonService.removeDownloadedLesson("student@brainery.test", downloadId))
                .thenReturn(DownloadedLessonResponse.removed(downloadId));

        mvc.perform(get("/api/me/downloaded-lessons").param("deviceId", "phone-1").principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].deviceId").value("phone-1"));
        mvc.perform(post("/api/me/downloaded-lessons")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "deviceId": "phone-1",
                                  "lessonId": "%s",
                                  "expireAt": "2026-07-01T00:00:00",
                                  "fileSize": 1024
                                }
                                """.formatted(lessonId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(downloadId.toString()));
        mvc.perform(patch("/api/me/downloaded-lessons/{downloadId}/remove", downloadId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REMOVED"));

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/me/downloaded-lessons")
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'deviceId')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'lessonId')]").exists());
    }

    @Test
    void instructorCourseControllerCoversListCreateUpdateDeleteAndValidation() throws Exception {
        MockMvc mvc = mockMvc(new InstructorCourseController(instructorCourseService), messageService);
        UUID courseId = UUID.randomUUID();
        UUID categoryId = UUID.randomUUID();
        CourseCreateRequest request = new CourseCreateRequest(categoryId, null, "Java", "java", "Intro", "BEGINNER", BigDecimal.TEN, null, null, "DRAFT", false);

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(instructorCourseService.searchInstructorCourses(eq("instructor@brainery.test"), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new CourseSummaryResponse(courseId, "Java", "java", "BEGINNER", BigDecimal.TEN, null, "Instructor", BigDecimal.ZERO, 0L, false))));
        when(instructorCourseService.createInstructorCourse(eq("instructor@brainery.test"), any(CourseCreateRequest.class)))
                .thenReturn(CourseDetailResponse.fromRequest(courseId, null, request));
        when(instructorCourseService.updateInstructorCourse(eq("instructor@brainery.test"), eq(courseId), any()))
                .thenReturn(CourseDetailResponse.empty(courseId, "DRAFT"));

        mvc.perform(get("/api/instructor/courses").principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].title").value("Java"));
        mvc.perform(post("/api/instructor/courses")
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "categoryId": "%s",
                                  "title": "Java",
                                  "slug": "java",
                                  "price": 10,
                                  "status": "DRAFT"
                                }
                                """.formatted(categoryId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Java"));
        mvc.perform(put("/api/instructor/courses/{courseId}", courseId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Java Updated\",\"price\":20}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DRAFT"));
        mvc.perform(delete("/api/instructor/courses/{courseId}", courseId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk());
        verify(instructorCourseService).deleteInstructorCourse("instructor@brainery.test", courseId);

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/instructor/courses")
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'categoryId')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists())
                .andExpect(jsonPath("$.data[?(@.field == 'slug')]").exists());
        verify(instructorCourseService, never()).createInstructorCourse(eq("nobody"), any(CourseCreateRequest.class));
    }
}
