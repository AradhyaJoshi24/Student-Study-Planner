package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.ProgressResponse;
import com.studentstudyplanner.dto.StudySessionRequest;
import com.studentstudyplanner.dto.StudySessionResponse;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.ProgressService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final ProgressService progressService;

    public ProgressController(ProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping
    public ProgressResponse getProgress(@AuthenticationPrincipal User user) {
        return progressService.getProgress(user);
    }

    @GetMapping("/sessions")
    public List<StudySessionResponse> findSessions(@AuthenticationPrincipal User user) {
        return progressService.findSessions(user);
    }

    @PostMapping("/sessions")
    @ResponseStatus(HttpStatus.CREATED)
    public StudySessionResponse recordSession(@Valid @RequestBody StudySessionRequest request,
                                              @AuthenticationPrincipal User user) {
        return progressService.recordSession(request, user);
    }
}
