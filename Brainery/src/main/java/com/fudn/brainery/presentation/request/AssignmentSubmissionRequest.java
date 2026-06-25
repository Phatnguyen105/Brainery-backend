package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request for submitting an assignment file.
 */
public record AssignmentSubmissionRequest(
        @NotBlank(message = "{validation.file_url_required}") String fileUrl
) {
}
