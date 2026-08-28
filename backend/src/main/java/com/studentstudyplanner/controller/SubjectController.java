package com.studentstudyplanner.controller;

import com.studentstudyplanner.dto.SubjectRequest;
import com.studentstudyplanner.dto.SubjectResponse;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.service.SubjectService;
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
@RequestMapping("/api/subjects")
public class SubjectController {

    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService) {
        this.subjectService = subjectService;
    }

    @GetMapping
    public List<SubjectResponse> findAll(@RequestParam(required = false) String query,
                                         @AuthenticationPrincipal User user) {
        return query == null ? subjectService.findAll(user) : subjectService.search(user, query);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SubjectResponse create(@Valid @RequestBody SubjectRequest request,
                                  @AuthenticationPrincipal User user) {
        return subjectService.create(request, user);
    }

    @PutMapping("/{id}")
    public SubjectResponse update(@PathVariable Long id,
                                  @Valid @RequestBody SubjectRequest request,
                                  @AuthenticationPrincipal User user) {
        return subjectService.update(id, request, user);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User user) {
        subjectService.delete(id, user);
    }
}
