package com.studentstudyplanner.dto;

import java.time.LocalDate;
import java.util.List;

public record WeeklyPlannerResponse(
        LocalDate weekStart,
        LocalDate weekEnd,
        List<PlannerDayResponse> days
) {
}
