package com.studentstudyplanner.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record CalendarEventResponse(
        String type,
        Long id,
        String title,
        Long subjectId,
        String subjectName,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        BigDecimal durationHours,
        String priority,
        String status,
        String location
) {
}
