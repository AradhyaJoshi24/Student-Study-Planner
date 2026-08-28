package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.AssignmentRequest;
import com.studentstudyplanner.dto.AssignmentResponse;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.AssignmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/assignments")
public class AssignmentController {

    private final AssignmentService assignmentService;

    public AssignmentController(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @GetMapping
    public List<AssignmentResponse> search(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) TaskPriority priority,
            @RequestParam(required = false) AssignmentStatus status,
            @RequestParam(required = false) String query,
            @AuthenticationPrincipal User user) {
        return assignmentService.search(user, subjectId, priority, status, query);
    }

    @GetMapping("/upcoming")
    public List<AssignmentResponse> upcoming(@AuthenticationPrincipal User user) {
        return assignmentService.upcoming(user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssignmentResponse create(@Valid @RequestBody AssignmentRequest request,
                                      @AuthenticationPrincipal User user) {
        return assignmentService.create(request, user);
    }

    @PutMapping("/{id}")
    public AssignmentResponse update(@PathVariable Long id,
                                     @Valid @RequestBody AssignmentRequest request,
                                     @AuthenticationPrincipal User user) {
        return assignmentService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        assignmentService.delete(id, user);
    }
}
