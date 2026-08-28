package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.TaskPriority;

import java.time.LocalDate;

public record AssignmentResponse(
        Long id,
        Long subjectId,
        String subjectName,
        String title,
        String description,
        LocalDate dueDate,
        TaskPriority priority,
        AssignmentStatus status,
        long daysRemaining
) {

    public static AssignmentResponse from(Assignment assignment, LocalDate today) {
        return new AssignmentResponse(
                assignment.getId(),
                assignment.getSubject().getId(),
                assignment.getSubject().getName(),
                assignment.getTitle(),
                assignment.getDescription(),
                assignment.getDueDate(),
                assignment.getPriority(),
                assignment.getStatus(),
                today.until(assignment.getDueDate()).getDays()
        );
    }
}
