package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.StudyTaskRequest;
import com.studentstudyplanner.dto.StudyTaskResponse;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.TaskStatus;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.StudyTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class StudyTaskController {

    private final StudyTaskService taskService;

    public StudyTaskController(StudyTaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<StudyTaskResponse> search(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) TaskStatus status,
            @RequestParam(required = false) LocalDate taskDate,
            @RequestParam(required = false) String query,
            @AuthenticationPrincipal User user) {
        return taskService.search(user, subjectId, priority, status, taskDate, query);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public StudyTaskResponse create(@Valid @RequestBody StudyTaskRequest request,
                                    @AuthenticationPrincipal User user) {
        return taskService.create(request, user);
    }

    @PutMapping("/{id}")
    public StudyTaskResponse update(@PathVariable Long id,
                                    @Valid @RequestBody StudyTaskRequest request,
                                    @AuthenticationPrincipal User user) {
        return taskService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        taskService.delete(id, user);
    }

    @PatchMapping("/{id}/complete")
    public StudyTaskResponse complete(@PathVariable Long id,
                                      @AuthenticationPrincipal User user) {
        return taskService.complete(id, user);
    }
}
