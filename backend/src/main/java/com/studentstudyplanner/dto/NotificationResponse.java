package com.studentstudyplanner.dto;

import java.time.LocalDate;

public record NotificationResponse(
        String type,
        String severity,
        Long itemId,
        String title,
        LocalDate date,
        String message
) {
}
