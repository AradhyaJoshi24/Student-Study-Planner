package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.PlannerDayResponse;
import com.studentstudyplanner.dto.WeeklyPlannerResponse;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.PlannerService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/planner")
public class PlannerController {

    private final PlannerService plannerService;

    public PlannerController(PlannerService plannerService) {
        this.plannerService = plannerService;
    }

    @GetMapping("/daily")
    public PlannerDayResponse daily(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal User user) {
        return plannerService.daily(user, date == null ? LocalDate.now() : date);
    }

    @GetMapping("/weekly")
    public WeeklyPlannerResponse weekly(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @AuthenticationPrincipal User user) {
        return plannerService.weekly(user, date == null ? LocalDate.now() : date);
    }
}
