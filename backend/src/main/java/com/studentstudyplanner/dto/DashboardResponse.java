package com.studentstudyplanner.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardResponse(
        String welcomeName,
        LocalDate date,
        int totalSubjects,
        int todayTaskCount,
        int todayCompletedTasks,
        int todayPendingTasks,
        BigDecimal todayStudyHours,
        BigDecimal weeklyStudyHours,
        int totalCompletedTasks,
        int totalPendingTasks,
        BigDecimal taskCompletionPercentage,
        BigDecimal totalPlannedStudyHours,
        BigDecimal totalCompletedStudyHours,
        BigDecimal overallStudyProgress,
        int overdueTaskCount,
        List<AssignmentResponse> upcomingAssignments,
        List<ExamResponse> upcomingExams
) {
}
