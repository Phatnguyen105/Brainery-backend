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

import com.fudn.brainery.application.service.CommentService;
import com.fudn.brainery.application.service.MessageService;
import com.fudn.brainery.application.service.QuizService;
import com.fudn.brainery.application.service.ReviewService;
import com.fudn.brainery.domain.exception.NotFoundException;
import com.fudn.brainery.presentation.request.CommentRequest;
import com.fudn.brainery.presentation.request.QuizRequest;
import com.fudn.brainery.presentation.request.QuizSubmissionRequest;
import com.fudn.brainery.presentation.request.ReviewRequest;
import com.fudn.brainery.presentation.response.CommentResponse;
import com.fudn.brainery.presentation.response.QuizResponse;
import com.fudn.brainery.presentation.response.QuizResultResponse;
import com.fudn.brainery.presentation.response.ReviewResponse;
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
class AssessmentDiscussionControllersApiTest extends ControllerApiTestSupport {

    @Mock
    private QuizService quizService;
    @Mock
    private ReviewService reviewService;
    @Mock
    private CommentService commentService;
    @Mock
    private MessageService messageService;

    @Test
    void quizControllerCoversListCreateUpdateDeleteSubmitResultAndValidation() throws Exception {
        MockMvc mvc = mockMvc(new QuizController(quizService), messageService);
        UUID lessonId = UUID.randomUUID();
        UUID quizId = UUID.randomUUID();
        UUID resultId = UUID.randomUUID();
        UUID questionId = UUID.randomUUID();
        UUID answerId = UUID.randomUUID();
        QuizRequest request = new QuizRequest("Quiz 1", "Basics", 70, List.of());

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(quizService.findLessonQuizzes("student@brainery.test", lessonId))
                .thenReturn(List.of(QuizResponse.fromRequest(quizId, lessonId, request)));
        when(quizService.createQuiz(eq("instructor@brainery.test"), eq(lessonId), any(QuizRequest.class)))
                .thenReturn(QuizResponse.fromRequest(quizId, lessonId, request));
        when(quizService.updateQuiz(eq("instructor@brainery.test"), eq(quizId), any(QuizRequest.class)))
                .thenReturn(QuizResponse.fromRequest(quizId, lessonId, request));
        when(quizService.submitQuiz(eq("student@brainery.test"), eq(quizId), any(QuizSubmissionRequest.class)))
                .thenReturn(QuizResultResponse.submitted(resultId, quizId, "student@brainery.test"));
        when(quizService.findQuizResult("student@brainery.test", quizId))
                .thenReturn(QuizResultResponse.submitted(resultId, quizId, "student@brainery.test"));

        mvc.perform(get("/api/lessons/{lessonId}/quizzes", lessonId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].title").value("Quiz 1"));
        mvc.perform(post("/api/instructor/lessons/{lessonId}/quizzes", lessonId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Quiz 1",
                                  "description": "Basics",
                                  "passingScore": 70,
                                  "questions": []
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(quizId.toString()));
        mvc.perform(put("/api/instructor/quizzes/{quizId}", quizId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Quiz 1\",\"passingScore\":70,\"questions\":[]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Quiz 1"));
        mvc.perform(post("/api/me/quizzes/{quizId}/submit", quizId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "answers": [
                                    { "questionId": "%s", "answerId": "%s" }
                                  ]
                                }
                                """.formatted(questionId, answerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(resultId.toString()));
        mvc.perform(get("/api/me/quizzes/{quizId}/result", quizId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quizId").value(quizId.toString()));
        mvc.perform(delete("/api/instructor/quizzes/{quizId}", quizId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk());
        verify(quizService).deleteQuiz("instructor@brainery.test", quizId);

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/instructor/lessons/{lessonId}/quizzes", lessonId)
                        .principal(principal("instructor@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'title')]").exists());
        mvc.perform(post("/api/me/quizzes/{quizId}/submit", quizId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'answers')]").exists());
        verify(quizService, never()).createQuiz(eq("nobody"), eq(lessonId), any(QuizRequest.class));
    }

    @Test
    void quizResultReturnsNotFoundWhenServiceThrows() throws Exception {
        MockMvc mvc = mockMvc(new QuizController(quizService), messageService);
        UUID quizId = UUID.randomUUID();
        when(messageService.getMessage("not_found.course")).thenReturn("Quiz result not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(quizService.findQuizResult("student@brainery.test", quizId))
                .thenThrow(exception);

        mvc.perform(get("/api/me/quizzes/{quizId}/result", quizId).principal(principal("student@brainery.test")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void reviewControllerCoversListCreateUpdateDeleteValidationAndNotFound() throws Exception {
        MockMvc mvc = mockMvc(new ReviewController(reviewService), messageService);
        UUID courseId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();
        ReviewRequest request = new ReviewRequest(5, "Great course");

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(reviewService.findCourseReviews(eq(courseId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(ReviewResponse.fromRequest(reviewId, courseId, "student@brainery.test", request))));
        when(reviewService.createReview(eq("student@brainery.test"), eq(courseId), any(ReviewRequest.class)))
                .thenReturn(ReviewResponse.fromRequest(reviewId, courseId, "student@brainery.test", request));
        when(reviewService.updateReview(eq("student@brainery.test"), eq(reviewId), any(ReviewRequest.class)))
                .thenReturn(ReviewResponse.fromRequest(reviewId, courseId, "student@brainery.test", new ReviewRequest(4, "Updated")));

        mvc.perform(get("/api/courses/{courseId}/reviews", courseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].rating").value(5));
        mvc.perform(post("/api/courses/{courseId}/reviews", courseId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":5,\"content\":\"Great course\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(reviewId.toString()));
        mvc.perform(put("/api/reviews/{reviewId}", reviewId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":4,\"content\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.rating").value(4));
        mvc.perform(delete("/api/reviews/{reviewId}", reviewId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk());
        verify(reviewService).deleteReview("student@brainery.test", reviewId);

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/courses/{courseId}/reviews", courseId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":6}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'rating')]").exists());

        when(messageService.getMessage("not_found.course")).thenReturn("Review not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(reviewService.updateReview(eq("student@brainery.test"), eq(reviewId), any(ReviewRequest.class)))
                .thenThrow(exception);
        mvc.perform(put("/api/reviews/{reviewId}", reviewId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"rating\":4,\"content\":\"Updated\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void commentControllerCoversListCreateUpdateDeletePinValidationAndNotFound() throws Exception {
        MockMvc mvc = mockMvc(new CommentController(commentService), messageService);
        UUID lessonId = UUID.randomUUID();
        UUID commentId = UUID.randomUUID();
        CommentRequest request = new CommentRequest("Question", null);

        when(messageService.getMessage("api.success")).thenReturn("Success");
        when(messageService.getMessage("api.created")).thenReturn("Created successfully");
        when(commentService.findLessonComments(eq(lessonId), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(CommentResponse.fromRequest(commentId, lessonId, "student@brainery.test", request))));
        when(commentService.createComment(eq("student@brainery.test"), eq(lessonId), any(CommentRequest.class)))
                .thenReturn(CommentResponse.fromRequest(commentId, lessonId, "student@brainery.test", request));
        when(commentService.updateComment(eq("student@brainery.test"), eq(commentId), any(CommentRequest.class)))
                .thenReturn(CommentResponse.fromRequest(commentId, lessonId, "student@brainery.test", new CommentRequest("Updated", null)));
        when(commentService.pinComment("instructor@brainery.test", commentId)).thenReturn(CommentResponse.pinned(commentId));

        mvc.perform(get("/api/lessons/{lessonId}/comments", lessonId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content[0].content").value("Question"));
        mvc.perform(post("/api/lessons/{lessonId}/comments", lessonId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Question\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").value(commentId.toString()));
        mvc.perform(put("/api/comments/{commentId}", commentId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"Updated\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").value("Updated"));
        mvc.perform(patch("/api/instructor/comments/{commentId}/pin", commentId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pinned").value(true));
        mvc.perform(delete("/api/comments/{commentId}", commentId).principal(principal("student@brainery.test")))
                .andExpect(status().isOk());
        verify(commentService).deleteComment("student@brainery.test", commentId);

        when(messageService.getMessage("api.validation_failed")).thenReturn("Validation failed");
        mvc.perform(post("/api/lessons/{lessonId}/comments", lessonId)
                        .principal(principal("student@brainery.test"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[?(@.field == 'content')]").exists());

        when(messageService.getMessage("not_found.course")).thenReturn("Comment not found");
        NotFoundException exception = new NotFoundException(messageService, "not_found.course");
        when(commentService.pinComment("instructor@brainery.test", commentId))
                .thenThrow(exception);
        mvc.perform(patch("/api/instructor/comments/{commentId}/pin", commentId).principal(principal("instructor@brainery.test")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}
