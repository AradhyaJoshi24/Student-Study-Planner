package com.studentstudyplanner.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record ProgressResponse(
        LocalDate date,
        BigDecimal totalPlannedHours,
        BigDecimal totalCompletedHours,
        BigDecimal overallProgressPercentage,
        BigDecimal weeklyStudyHours,
        BigDecimal monthlyStudyHours,
        List<SubjectProgressResponse> subjectProgress
) {
}
