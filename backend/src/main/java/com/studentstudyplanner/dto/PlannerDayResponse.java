package com.studentstudyplanner.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PlannerDayResponse(
        LocalDate date,
        List<StudyTaskResponse> tasks,
        BigDecimal totalHours
) {
}
