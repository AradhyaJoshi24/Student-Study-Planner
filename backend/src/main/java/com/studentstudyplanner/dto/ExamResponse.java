package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.Exam;

import java.time.LocalDate;
import java.time.LocalTime;

public record ExamResponse(
        Long id,
        Long subjectId,
        String subjectName,
        String examName,
        LocalDate examDate,
        LocalTime examTime,
        String location,
        int preparationPercentage,
        long daysRemaining
) {

    public static ExamResponse from(Exam exam, LocalDate today) {
        return new ExamResponse(
                exam.getId(),
                exam.getSubject().getId(),
                exam.getSubject().getName(),
                exam.getExamName(),
                exam.getExamDate(),
                exam.getExamTime(),
                exam.getLocation(),
                exam.getPreparationPercentage(),
                today.until(exam.getExamDate()).getDays()
        );
    }
}
