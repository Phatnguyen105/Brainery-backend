package com.fudn.brainery.presentation.response;

import com.fudn.brainery.presentation.request.CommentRequest;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Response for lesson comments and replies.
 */
public record CommentResponse(UUID id, UUID lessonId, String userEmail, String content, UUID parentCommentId, Boolean pinned, LocalDateTime createdAt) {
    public static CommentResponse fromRequest(UUID id, UUID lessonId, String userEmail, CommentRequest request) {
        return new CommentResponse(id, lessonId, userEmail, request.content(), request.parentCommentId(), false, LocalDateTime.now());
    }

    public static CommentResponse pinned(UUID id) {
        return new CommentResponse(id, null, null, null, null, true, LocalDateTime.now());
    }
}
