package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.ExamRequest;
import com.studentstudyplanner.dto.ExamResponse;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.ExamService;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    @GetMapping
    public List<ExamResponse> search(
            @RequestParam(required = false) Long subjectId,
            @RequestParam(required = false) LocalDate examDate,
            @RequestParam(required = false) String query,
            @AuthenticationPrincipal User user) {
        return examService.search(user, subjectId, examDate, query);
    }

    @GetMapping("/upcoming")
    public List<ExamResponse> upcoming(@AuthenticationPrincipal User user) {
        return examService.upcoming(user);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExamResponse create(@Valid @RequestBody ExamRequest request,
                               @AuthenticationPrincipal User user) {
        return examService.create(request, user);
    }

    @PutMapping("/{id}")
    public ExamResponse update(@PathVariable Long id,
                               @Valid @RequestBody ExamRequest request,
                               @AuthenticationPrincipal User user) {
        return examService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        examService.delete(id, user);
    }
}
