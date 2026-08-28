package com.studentstudyplanner.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StudySessionRequest(
        @NotNull(message = "Subject is required")
        Long subjectId,

        @NotNull(message = "Session date is required")
        LocalDate sessionDate,

        @NotNull(message = "Duration is required")
        @DecimalMin(value = "0.01", message = "Duration must be greater than zero")
        BigDecimal durationHours,

        @Size(max = 500, message = "Notes must be 500 characters or fewer")
        String notes
) {
}
