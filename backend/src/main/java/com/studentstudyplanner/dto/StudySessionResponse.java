package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.StudySession;

import java.math.BigDecimal;
import java.time.LocalDate;

public record StudySessionResponse(
        Long id,
        Long subjectId,
        String subjectName,
        LocalDate sessionDate,
        BigDecimal durationHours,
        String notes
) {

    public static StudySessionResponse from(StudySession session) {
        return new StudySessionResponse(
                session.getId(),
                session.getSubject().getId(),
                session.getSubject().getName(),
                session.getSessionDate(),
                session.getDurationHours(),
                session.getNotes()
        );
    }
}
