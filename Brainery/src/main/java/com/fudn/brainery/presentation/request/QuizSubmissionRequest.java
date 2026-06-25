package com.fudn.brainery.presentation.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

/**
 * Request for submitting quiz answers.
 */
public record QuizSubmissionRequest(
        @NotNull(message = "{validation.answers_required}") List<@Valid SubmittedAnswer> answers
) {
    public record SubmittedAnswer(
            @NotNull(message = "{validation.question_id_required}") UUID questionId,
            UUID answerId,
            String answerText
    ) {
    }
}
