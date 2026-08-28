package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.StudyTaskRequest;
import com.studentstudyplanner.dto.StudyTaskResponse;
import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.TaskStatus;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.StudyTaskRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StudyTaskService {

    private final StudyTaskRepository taskRepository;
    private final SubjectRepository subjectRepository;

    public StudyTaskService(StudyTaskRepository taskRepository, SubjectRepository subjectRepository) {
        this.taskRepository = taskRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<StudyTaskResponse> search(User user, Long subjectId, TaskPriority priority,
                          TaskStatus status, LocalDate taskDate, String query) {
        return taskRepository.search(user, subjectId, priority, status, taskDate,
                normalizeQuery(query)).stream()
                .map(StudyTaskResponse::from)
                .toList();
    }

    public StudyTaskResponse create(StudyTaskRequest request, User user) {
        StudyTask task = new StudyTask();
        task.setUser(user);
        applyRequest(task, request, user);
        return StudyTaskResponse.from(taskRepository.save(task));
    }

    public StudyTaskResponse update(Long id, StudyTaskRequest request, User user) {
        StudyTask task = findOwnedTask(id, user);
        applyRequest(task, request, user);
        return StudyTaskResponse.from(taskRepository.save(task));
    }

    public void delete(Long id, User user) {
        taskRepository.delete(findOwnedTask(id, user));
    }

    public StudyTaskResponse complete(Long id, User user) {
        StudyTask task = findOwnedTask(id, user);
        task.setStatus(TaskStatus.COMPLETED);
        return StudyTaskResponse.from(taskRepository.save(task));
    }

    private StudyTask findOwnedTask(Long id, User user) {
        return taskRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Study task not found"));
    }

    private void applyRequest(StudyTask task, StudyTaskRequest request, User user) {
        Subject subject = subjectRepository.findByIdAndUser(request.subjectId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Subject not found"));

        task.setSubject(subject);
        task.setTitle(request.title().trim());
        task.setDescription(request.description() == null || request.description().isBlank()
                ? null : request.description().trim());
        task.setTaskDate(request.taskDate());
        task.setStartTime(request.startTime());
        task.setEndTime(request.endTime());
        task.setPriority(request.priority() == null ? TaskPriority.MEDIUM : request.priority());
        task.setStatus(request.status() == null ? TaskStatus.PENDING : request.status());
        task.setDurationHours(request.durationHours());
    }

    private String normalizeQuery(String query) {
        return query == null || query.isBlank() ? null : query.trim();
    }
}
