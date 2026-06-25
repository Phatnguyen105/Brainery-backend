package com.fudn.brainery.presentation.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

/**
 * Request for changing display order of sections or lessons.
 */
public record ReorderRequest(
        @NotNull(message = "{validation.items_required}") List<@Valid ReorderItem> items
) {
    public record ReorderItem(
            @NotNull(message = "{validation.id_required}") UUID id,
            @NotNull(message = "{validation.sort_order_required}") Integer sortOrder
    ) {
    }
}
