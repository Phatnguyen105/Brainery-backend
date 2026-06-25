package com.fudn.brainery.presentation.controller;

import com.fudn.brainery.application.service.QuizService;
import com.fudn.brainery.presentation.request.QuizRequest;
import com.fudn.brainery.presentation.request.QuizSubmissionRequest;
import com.fudn.brainery.presentation.response.ApiResponse;
import com.fudn.brainery.presentation.response.QuizResponse;
import com.fudn.brainery.presentation.response.QuizResultResponse;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Quiz APIs for instructors and enrolled learners.
 */
@RestController
@RequestMapping("/api")
public class QuizController extends BaseController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/lessons/{lessonId}/quizzes")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<List<QuizResponse>>> lessonQuizzes(Principal principal, @PathVariable UUID lessonId) {
        return ok(quizService.findLessonQuizzes(principal.getName(), lessonId));
    }

    @PostMapping("/instructor/lessons/{lessonId}/quizzes")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<QuizResponse>> create(Principal principal, @PathVariable UUID lessonId, @Valid @RequestBody QuizRequest request) {
        return created(quizService.createQuiz(principal.getName(), lessonId, request));
    }

    @PutMapping("/instructor/quizzes/{quizId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<QuizResponse>> update(Principal principal, @PathVariable UUID quizId, @Valid @RequestBody QuizRequest request) {
        return ok(quizService.updateQuiz(principal.getName(), quizId, request));
    }

    @DeleteMapping("/instructor/quizzes/{quizId}")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public ResponseEntity<ApiResponse<Void>> delete(Principal principal, @PathVariable UUID quizId) {
        quizService.deleteQuiz(principal.getName(), quizId);
        return ok(null);
    }

    @PostMapping("/me/quizzes/{quizId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<QuizResultResponse>> submit(Principal principal, @PathVariable UUID quizId, @Valid @RequestBody QuizSubmissionRequest request) {
        return created(quizService.submitQuiz(principal.getName(), quizId, request));
    }

    @GetMapping("/me/quizzes/{quizId}/result")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<ApiResponse<QuizResultResponse>> result(Principal principal, @PathVariable UUID quizId) {
        return ok(quizService.findQuizResult(principal.getName(), quizId));
    }
}
