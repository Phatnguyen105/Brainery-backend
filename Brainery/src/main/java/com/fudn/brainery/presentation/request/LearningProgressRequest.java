package com.fudn.brainery.presentation.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Request for tracking video watch progress and lesson completion.
 */
public record LearningProgressRequest(
        @NotNull(message = "{validation.watched_seconds_required}") @Min(value = 0, message = "{validation.watched_seconds_invalid}") Integer watchedSeconds,
        @Min(value = 0, message = "{validation.last_position_invalid}") Integer lastPositionSeconds,
        @DecimalMin(value = "0.0", message = "{validation.completed_percent_invalid}") @DecimalMax(value = "100.0", message = "{validation.completed_percent_invalid}") BigDecimal completedPercent,
        Boolean isCompleted
) {
}
