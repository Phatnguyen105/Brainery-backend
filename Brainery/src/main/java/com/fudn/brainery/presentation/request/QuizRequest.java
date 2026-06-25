package com.fudn.brainery.presentation.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import java.util.UUID;

/**
 * Request for creating or updating quizzes with questions and answers.
 */
public record QuizRequest(
        @NotBlank(message = "{validation.title_required}") String title,
        String description,
        Integer passingScore,
        List<@Valid QuestionRequest> questions
) {
    public record QuestionRequest(UUID id, String questionText, String questionType, List<AnswerRequest> answers) {
    }

    public record AnswerRequest(UUID id, String answerText, Boolean correct) {
    }
}
