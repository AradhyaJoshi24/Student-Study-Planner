package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.TaskStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record StudyTaskResponse(
        Long id,
        Long subjectId,
        String subjectName,
        String title,
        String description,
        LocalDate taskDate,
        LocalTime startTime,
        LocalTime endTime,
        TaskPriority priority,
        TaskStatus status,
        BigDecimal durationHours
) {

    public static StudyTaskResponse from(StudyTask task) {
        return new StudyTaskResponse(
                task.getId(),
                task.getSubject().getId(),
                task.getSubject().getName(),
                task.getTitle(),
                task.getDescription(),
                task.getTaskDate(),
                task.getStartTime(),
                task.getEndTime(),
                task.getPriority(),
                task.getStatus(),
                task.getDurationHours()
        );
    }
}
