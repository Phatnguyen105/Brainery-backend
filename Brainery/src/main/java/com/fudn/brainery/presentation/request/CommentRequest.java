package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import java.util.UUID;

/**
 * Request for lesson comments and replies.
 */
public record CommentRequest(
        @NotBlank(message = "{validation.content_required}") String content,
        UUID parentCommentId
) {
}
