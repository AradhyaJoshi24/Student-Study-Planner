package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.AssignmentResponse;
import com.studentstudyplanner.dto.DashboardResponse;
import com.studentstudyplanner.dto.ExamResponse;
import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.Exam;
import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.TaskStatus;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.AssignmentRepository;
import com.studentstudyplanner.repository.ExamRepository;
import com.studentstudyplanner.repository.StudyTaskRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class DashboardService {

    private final SubjectRepository subjectRepository;
    private final StudyTaskRepository taskRepository;
    private final AssignmentRepository assignmentRepository;
    private final ExamRepository examRepository;

    public DashboardService(SubjectRepository subjectRepository,
                            StudyTaskRepository taskRepository,
                            AssignmentRepository assignmentRepository,
                            ExamRepository examRepository) {
        this.subjectRepository = subjectRepository;
        this.taskRepository = taskRepository;
        this.assignmentRepository = assignmentRepository;
        this.examRepository = examRepository;
    }

    public DashboardResponse getDashboard(User user) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        var subjects = subjectRepository.findByUser(user);
        List<StudyTask> tasks = taskRepository.findByUser(user);
        List<StudyTask> todayTasks = tasks.stream()
                .filter(task -> task.getTaskDate().equals(today))
                .toList();
        List<StudyTask> weeklyTasks = tasks.stream()
                .filter(task -> !task.getTaskDate().isBefore(weekStart)
                        && !task.getTaskDate().isAfter(weekEnd))
                .toList();

        BigDecimal plannedHours = subjects.stream()
                .map(subject -> subject.getPlannedHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal completedHours = subjects.stream()
                .map(subject -> subject.getCompletedHours())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        List<Assignment> upcomingAssignments = assignmentRepository
                .findByUserAndDueDateGreaterThanEqualAndStatusNotOrderByDueDateAsc(
                        user, today, AssignmentStatus.SUBMITTED);
        List<Exam> upcomingExams = examRepository
                .findByUserAndExamDateGreaterThanEqualOrderByExamDateAscExamTimeAsc(user, today);
        int completedTasks = countByStatus(tasks, TaskStatus.COMPLETED);
        int pendingTasks = tasks.size() - completedTasks;

        return new DashboardResponse(
                user.getName(),
                today,
                subjects.size(),
                todayTasks.size(),
                countByStatus(todayTasks, TaskStatus.COMPLETED),
                todayTasks.size() - countByStatus(todayTasks, TaskStatus.COMPLETED),
                sumHours(todayTasks),
                sumHours(weeklyTasks),
                completedTasks,
                pendingTasks,
                percentage(completedTasks, tasks.size()),
                plannedHours,
                completedHours,
                percentage(completedHours, plannedHours),
                (int) tasks.stream()
                        .filter(task -> task.getTaskDate().isBefore(today)
                                && task.getStatus() != TaskStatus.COMPLETED)
                        .count(),
                upcomingAssignments.stream().limit(5)
                        .map(assignment -> AssignmentResponse.from(assignment, today)).toList(),
                upcomingExams.stream().limit(5)
                        .map(exam -> ExamResponse.from(exam, today)).toList()
        );
    }

    private int countByStatus(List<StudyTask> tasks, TaskStatus status) {
        return (int) tasks.stream().filter(task -> task.getStatus() == status).count();
    }

    private BigDecimal sumHours(List<StudyTask> tasks) {
        return tasks.stream()
                .map(StudyTask::getDurationHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal percentage(Number completed, Number total) {
        BigDecimal completedValue = new BigDecimal(completed.toString());
        BigDecimal totalValue = new BigDecimal(total.toString());
        return totalValue.signum() == 0
                ? BigDecimal.ZERO
                : completedValue.multiply(BigDecimal.valueOf(100))
                        .divide(totalValue, 2, RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100));
    }
}
