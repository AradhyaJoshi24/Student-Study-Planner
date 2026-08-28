package com.studentstudyplanner.dto;

import java.math.BigDecimal;

public record SubjectProgressResponse(
        Long subjectId,
        String subjectName,
        BigDecimal plannedHours,
        BigDecimal completedHours,
        BigDecimal progressPercentage
) {
}
