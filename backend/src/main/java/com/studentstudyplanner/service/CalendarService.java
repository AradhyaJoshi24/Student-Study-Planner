package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.CalendarEventResponse;
import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.Exam;
import com.studentstudyplanner.entity.StudySession;
import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.AssignmentRepository;
import com.studentstudyplanner.repository.ExamRepository;
import com.studentstudyplanner.repository.StudySessionRepository;
import com.studentstudyplanner.repository.StudyTaskRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
public class CalendarService {

    private final StudyTaskRepository taskRepository;
    private final AssignmentRepository assignmentRepository;
    private final ExamRepository examRepository;
    private final StudySessionRepository sessionRepository;

    public CalendarService(StudyTaskRepository taskRepository,
                           AssignmentRepository assignmentRepository,
                           ExamRepository examRepository,
                           StudySessionRepository sessionRepository) {
        this.taskRepository = taskRepository;
        this.assignmentRepository = assignmentRepository;
        this.examRepository = examRepository;
        this.sessionRepository = sessionRepository;
    }

    public List<CalendarEventResponse> findEvents(User user, LocalDate startDate, LocalDate endDate) {
        Stream<CalendarEventResponse> tasks = taskRepository
                .findByUserAndTaskDateBetweenOrderByTaskDateAsc(user, startDate, endDate).stream()
                .map(this::fromTask);
        Stream<CalendarEventResponse> assignments = assignmentRepository
                .findByUserAndDueDateBetweenOrderByDueDateAsc(user, startDate, endDate).stream()
                .map(this::fromAssignment);
        Stream<CalendarEventResponse> exams = examRepository
                .findByUserAndExamDateBetweenOrderByExamDateAscExamTimeAsc(user, startDate, endDate).stream()
                .map(this::fromExam);
        Stream<CalendarEventResponse> sessions = sessionRepository
                .findByUserAndSessionDateBetween(user, startDate, endDate).stream()
                .map(this::fromSession);

        return Stream.of(tasks, assignments, exams, sessions)
                .flatMap(stream -> stream)
                .sorted(Comparator.comparing(CalendarEventResponse::date)
                        .thenComparing(event -> event.startTime() == null
                                ? LocalTime.MIDNIGHT : event.startTime()))
                .toList();
    }

    private CalendarEventResponse fromTask(StudyTask task) {
        return new CalendarEventResponse("TASK", task.getId(), task.getTitle(),
                task.getSubject().getId(), task.getSubject().getName(), task.getTaskDate(),
                task.getStartTime(), task.getEndTime(), task.getDurationHours(),
                task.getPriority().name(), task.getStatus().name(), null);
    }

    private CalendarEventResponse fromAssignment(Assignment assignment) {
        return new CalendarEventResponse("ASSIGNMENT", assignment.getId(), assignment.getTitle(),
                assignment.getSubject().getId(), assignment.getSubject().getName(), assignment.getDueDate(),
                null, null, null, assignment.getPriority().name(), assignment.getStatus().name(), null);
    }

    private CalendarEventResponse fromExam(Exam exam) {
        return new CalendarEventResponse("EXAM", exam.getId(), exam.getExamName(),
                exam.getSubject().getId(), exam.getSubject().getName(), exam.getExamDate(),
                exam.getExamTime(), null, null, null, null, exam.getLocation());
    }

    private CalendarEventResponse fromSession(StudySession session) {
        return new CalendarEventResponse("STUDY_SESSION", session.getId(), "Study session",
                session.getSubject().getId(), session.getSubject().getName(), session.getSessionDate(),
                null, null, session.getDurationHours(), null, null, null);
    }
}
