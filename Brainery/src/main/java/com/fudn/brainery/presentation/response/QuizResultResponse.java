package com.fudn.brainery.presentation.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for calculated quiz scores.
 */
public record QuizResultResponse(UUID id, UUID quizId, String userEmail, BigDecimal score, Boolean passed, LocalDateTime submittedAt) {
    public static QuizResultResponse submitted(UUID id, UUID quizId, String userEmail) {
        return new QuizResultResponse(id, quizId, userEmail, BigDecimal.ZERO, false, LocalDateTime.now());
    }

    public static QuizResultResponse empty(UUID quizId) {
        return new QuizResultResponse(null, quizId, null, BigDecimal.ZERO, false, null);
    }
}
