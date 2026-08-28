package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.PlannerDayResponse;
import com.studentstudyplanner.dto.StudyTaskResponse;
import com.studentstudyplanner.dto.WeeklyPlannerResponse;
import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.StudyTaskRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class PlannerService {

    private final StudyTaskRepository taskRepository;

    public PlannerService(StudyTaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public PlannerDayResponse daily(User user, LocalDate date) {
        List<StudyTask> tasks = taskRepository
                .findByUserAndTaskDateBetweenOrderByTaskDateAscStartTimeAsc(user, date, date);
        return toDayResponse(date, tasks);
    }

    public WeeklyPlannerResponse weekly(User user, LocalDate requestedDate) {
        LocalDate weekStart = requestedDate.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        List<StudyTask> tasks = taskRepository
                .findByUserAndTaskDateBetweenOrderByTaskDateAscStartTimeAsc(user, weekStart, weekEnd);
        Map<LocalDate, List<StudyTask>> tasksByDate = tasks.stream()
                .collect(Collectors.groupingBy(StudyTask::getTaskDate));

        List<PlannerDayResponse> days = java.util.stream.IntStream.range(0, 7)
                .mapToObj(offset -> {
                    LocalDate date = weekStart.plusDays(offset);
                    return toDayResponse(date, tasksByDate.getOrDefault(date, List.of()));
                })
                .toList();

        return new WeeklyPlannerResponse(weekStart, weekEnd, days);
    }

    private PlannerDayResponse toDayResponse(LocalDate date, List<StudyTask> tasks) {
        BigDecimal totalHours = tasks.stream()
                .map(StudyTask::getDurationHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new PlannerDayResponse(
                date,
                tasks.stream().map(StudyTaskResponse::from).toList(),
                totalHours
        );
    }
}
