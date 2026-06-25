package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LookupRequest(
        @NotBlank(message = "{validation.name_required}")
        @Size(max = 150)
        String name,

        @NotBlank(message = "{validation.slug_required}")
        @Size(max = 180)
        String slug
) {
}
