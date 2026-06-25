package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.AssignmentRequest;
import com.fudn.brainery.presentation.request.AssignmentSubmissionRequest;
import com.fudn.brainery.presentation.request.GradeSubmissionRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for assignments, submissions, and grading.
 */
public record AssignmentResponse(UUID id, UUID lessonId, UUID assignmentId, String userEmail, String title, String fileUrl, Integer score, String feedback, LocalDateTime createdAt) {
    public static AssignmentResponse fromRequest(UUID id, UUID lessonId, AssignmentRequest request) {
        return new AssignmentResponse(id, lessonId, null, null, request.title(), null, null, null, LocalDateTime.now());
    }

    public static AssignmentResponse submission(UUID id, UUID assignmentId, String userEmail, AssignmentSubmissionRequest request) {
        return new AssignmentResponse(id, null, assignmentId, userEmail, null, request.fileUrl(), null, null, LocalDateTime.now());
    }

    public static AssignmentResponse graded(UUID submissionId, GradeSubmissionRequest request) {
        return new AssignmentResponse(submissionId, null, null, null, null, null, request.score(), request.feedback(), LocalDateTime.now());
    }
}
