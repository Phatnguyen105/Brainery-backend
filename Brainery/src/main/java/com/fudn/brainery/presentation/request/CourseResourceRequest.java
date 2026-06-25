package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;

/**
 * Request for adding or updating downloadable course/lesson resources.
 */
public record CourseResourceRequest(
        @NotBlank(message = "{validation.title_required}") String title,
        @NotBlank(message = "{validation.resource_type_required}") String resourceType,
        @NotBlank(message = "{validation.resource_url_required}") String resourceUrl,
        Long fileSize,
        Boolean isDownloadable
) {
}
