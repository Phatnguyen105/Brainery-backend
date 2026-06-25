package com.fudn.brainery.application.service;
import com.fudn.brainery.domain.repository.QuizRepository;
import com.fudn.brainery.presentation.request.*;
import com.fudn.brainery.presentation.response.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class QuizService {
    private final QuizRepository repository;
    public QuizService(QuizRepository repository) { this.repository = repository; }
    public List<QuizResponse> findLessonQuizzes(String userEmail, UUID lessonId) { return repository.findLessonQuizzes(userEmail, lessonId); }
    @Transactional public QuizResponse createQuiz(String instructorEmail, UUID lessonId, QuizRequest request) { return repository.createQuiz(instructorEmail, lessonId, request); }
    @Transactional public QuizResponse updateQuiz(String instructorEmail, UUID quizId, QuizRequest request) { return repository.updateQuiz(instructorEmail, quizId, request); }
    @Transactional public void deleteQuiz(String instructorEmail, UUID quizId) { repository.deleteQuiz(instructorEmail, quizId); }
    @Transactional public QuizResultResponse submitQuiz(String userEmail, UUID quizId, QuizSubmissionRequest request) { return repository.submitQuiz(userEmail, quizId, request); }
    public QuizResultResponse findQuizResult(String userEmail, UUID quizId) { return repository.findQuizResult(userEmail, quizId); }
}
