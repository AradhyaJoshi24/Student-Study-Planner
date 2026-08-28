package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.NotificationResponse;
import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.Exam;
import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.TaskStatus;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.AssignmentRepository;
import com.studentstudyplanner.repository.ExamRepository;
import com.studentstudyplanner.repository.StudyTaskRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class NotificationService {

    private final StudyTaskRepository taskRepository;
    private final AssignmentRepository assignmentRepository;
    private final ExamRepository examRepository;

    public NotificationService(StudyTaskRepository taskRepository,
                               AssignmentRepository assignmentRepository,
                               ExamRepository examRepository) {
        this.taskRepository = taskRepository;
        this.assignmentRepository = assignmentRepository;
        this.examRepository = examRepository;
    }

    public List<NotificationResponse> findNotifications(User user) {
        LocalDate today = LocalDate.now();
        LocalDate reminderLimit = today.plusDays(3);
        List<NotificationResponse> notifications = new ArrayList<>();

        for (StudyTask task : taskRepository.findByUser(user)) {
            if (task.getStatus() == TaskStatus.COMPLETED) {
                continue;
            }
            if (task.getTaskDate().isBefore(today)) {
                notifications.add(new NotificationResponse(
                        "TASK", "URGENT", task.getId(), task.getTitle(), task.getTaskDate(),
                        "Overdue task: " + task.getTitle()));
            } else if (task.getTaskDate().equals(today)) {
                notifications.add(new NotificationResponse(
                        "TASK", "INFO", task.getId(), task.getTitle(), task.getTaskDate(),
                        "Pending task for today: " + task.getTitle()));
            }
        }

        for (Assignment assignment : assignmentRepository.findByUser(user)) {
            if (assignment.getStatus() != AssignmentStatus.SUBMITTED
                    && !assignment.getDueDate().isBefore(today)
                    && !assignment.getDueDate().isAfter(reminderLimit)) {
                notifications.add(new NotificationResponse(
                        "ASSIGNMENT", assignment.getDueDate().equals(today) ? "URGENT" : "INFO",
                        assignment.getId(), assignment.getTitle(), assignment.getDueDate(),
                        "Assignment due " + dueDescription(assignment.getDueDate(), today)
                                + ": " + assignment.getTitle()));
            }
        }

        for (Exam exam : examRepository.findByUser(user)) {
            if (!exam.getExamDate().isBefore(today) && !exam.getExamDate().isAfter(reminderLimit)) {
                notifications.add(new NotificationResponse(
                        "EXAM", exam.getExamDate().equals(today) ? "URGENT" : "INFO",
                        exam.getId(), exam.getExamName(), exam.getExamDate(),
                        "Exam " + dueDescription(exam.getExamDate(), today)
                                + ": " + exam.getExamName()));
            }
        }

        return notifications.stream()
                .sorted(Comparator.comparing(NotificationResponse::date)
                .thenComparing(notification -> notification.severity().equals("URGENT") ? 0 : 1))
                .toList();
    }

    private String dueDescription(LocalDate date, LocalDate today) {
        long days = today.until(date).getDays();
        return days == 0 ? "today" : days == 1 ? "tomorrow" : "in " + days + " days";
    }
}
