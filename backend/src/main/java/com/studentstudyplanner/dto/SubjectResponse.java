package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.Subject;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record SubjectResponse(
        Long id,
        String name,
        String code,
        String description,
        String teacherName,
        BigDecimal plannedHours,
        BigDecimal completedHours,
        BigDecimal progressPercentage
) {

    public static SubjectResponse from(Subject subject) {
        BigDecimal planned = subject.getPlannedHours();
        BigDecimal completed = subject.getCompletedHours();
        BigDecimal progress = planned.signum() == 0
                ? BigDecimal.ZERO
                : completed.multiply(BigDecimal.valueOf(100))
                        .divide(planned, 2, RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100));

        return new SubjectResponse(
                subject.getId(),
                subject.getName(),
                subject.getCode(),
                subject.getDescription(),
                subject.getTeacherName(),
                planned,
                completed,
                progress
        );
    }
}
