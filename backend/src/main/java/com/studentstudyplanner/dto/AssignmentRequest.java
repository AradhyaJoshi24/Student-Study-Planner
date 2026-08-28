package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AssignmentRequest(
        @NotBlank(message = "Assignment title is required")
        @Size(max = 150, message = "Assignment title must be 150 characters or fewer")
        String title,

        @Size(max = 1000, message = "Description must be 1000 characters or fewer")
        String description,

        @NotNull(message = "Subject is required")
        Long subjectId,

        @NotNull(message = "Due date is required")
        LocalDate dueDate,

        TaskPriority priority,

        AssignmentStatus status
) {
}
