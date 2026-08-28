package com.studentstudyplanner.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalTime;

public record ExamRequest(
        @NotBlank(message = "Exam name is required")
        @Size(max = 150, message = "Exam name must be 150 characters or fewer")
        String examName,

        @NotNull(message = "Subject is required")
        Long subjectId,

        @NotNull(message = "Exam date is required")
        LocalDate examDate,

        @NotNull(message = "Exam time is required")
        LocalTime examTime,

        @Size(max = 150, message = "Location must be 150 characters or fewer")
        String location,

        @Min(value = 0, message = "Preparation percentage cannot be below 0")
        @Max(value = 100, message = "Preparation percentage cannot exceed 100")
        Integer preparationPercentage
) {
}
