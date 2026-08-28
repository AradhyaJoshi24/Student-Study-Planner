package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.TaskStatus;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record StudyTaskRequest(
        @NotBlank(message = "Task title is required")
        @Size(max = 150, message = "Task title must be 150 characters or fewer")
        String title,

        @Size(max = 1000, message = "Description must be 1000 characters or fewer")
        String description,

        @NotNull(message = "Subject is required")
        Long subjectId,

        @NotNull(message = "Task date is required")
        LocalDate taskDate,

        @NotNull(message = "Start time is required")
        LocalTime startTime,

        @NotNull(message = "End time is required")
        LocalTime endTime,

        TaskPriority priority,

        TaskStatus status,

        @NotNull(message = "Duration is required")
        @DecimalMin(value = "0.01", message = "Duration must be greater than zero")
        BigDecimal durationHours
) {

    @AssertTrue(message = "End time must be after start time")
    public boolean isTimeRangeValid() {
        return startTime != null && endTime != null && endTime.isAfter(startTime);
    }
}
