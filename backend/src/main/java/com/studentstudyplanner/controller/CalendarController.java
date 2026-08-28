package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.CalendarEventResponse;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.CalendarService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping
    public List<CalendarEventResponse> findEvents(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @AuthenticationPrincipal User user) {
        LocalDate today = LocalDate.now();
        LocalDate resolvedStart = startDate == null ? today.withDayOfMonth(1) : startDate;
        LocalDate resolvedEnd = endDate == null ? YearMonth.from(resolvedStart).atEndOfMonth() : endDate;
        if (resolvedEnd.isBefore(resolvedStart)) {
            throw new IllegalArgumentException("End date must not be before start date");
        }
        return calendarService.findEvents(user, resolvedStart, resolvedEnd);
    }
}
