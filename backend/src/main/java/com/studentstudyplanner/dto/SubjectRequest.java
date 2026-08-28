package com.studentstudyplanner.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record SubjectRequest(
        @NotBlank(message = "Subject name is required")
        @Size(max = 100, message = "Subject name must be 100 characters or fewer")
        String name,

        @Size(max = 30, message = "Subject code must be 30 characters or fewer")
        String code,

        @Size(max = 500, message = "Description must be 500 characters or fewer")
        String description,

        @Size(max = 100, message = "Teacher name must be 100 characters or fewer")
        String teacherName,

        @DecimalMin(value = "0.0", message = "Planned hours cannot be negative")
        BigDecimal plannedHours,

        @DecimalMin(value = "0.0", message = "Completed hours cannot be negative")
        BigDecimal completedHours
) {
}
