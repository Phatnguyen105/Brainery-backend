package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotNull;

/**
 * Request for grading assignment submissions.
 */
public record GradeSubmissionRequest(
        @NotNull(message = "{validation.score_required}") Integer score,
        String feedback
) {
}
