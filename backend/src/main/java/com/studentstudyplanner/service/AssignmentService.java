package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.AssignmentRequest;
import com.studentstudyplanner.dto.AssignmentResponse;
import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.AssignmentRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final SubjectRepository subjectRepository;

    public AssignmentService(AssignmentRepository assignmentRepository, SubjectRepository subjectRepository) {
        this.assignmentRepository = assignmentRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<AssignmentResponse> search(User user, Long subjectId, TaskPriority priority,
                           AssignmentStatus status, String query) {
        return toResponses(assignmentRepository.search(user, subjectId, priority, status,
            normalizeQuery(query)));
    }

    public List<AssignmentResponse> upcoming(User user) {
        return toResponses(assignmentRepository
                .findByUserAndDueDateGreaterThanEqualAndStatusNotOrderByDueDateAsc(
                        user, LocalDate.now(), AssignmentStatus.SUBMITTED));
    }

    public AssignmentResponse create(AssignmentRequest request, User user) {
        Assignment assignment = new Assignment();
        assignment.setUser(user);
        applyRequest(assignment, request, user);
        return toResponse(assignmentRepository.save(assignment));
    }

    public AssignmentResponse update(Long id, AssignmentRequest request, User user) {
        Assignment assignment = findOwnedAssignment(id, user);
        applyRequest(assignment, request, user);
        return toResponse(assignmentRepository.save(assignment));
    }

    public void delete(Long id, User user) {
        assignmentRepository.delete(findOwnedAssignment(id, user));
    }

    private Assignment findOwnedAssignment(Long id, User user) {
        return assignmentRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Assignment not found"));
    }

    private void applyRequest(Assignment assignment, AssignmentRequest request, User user) {
        Subject subject = subjectRepository.findByIdAndUser(request.subjectId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Subject not found"));

        assignment.setSubject(subject);
        assignment.setTitle(request.title().trim());
        assignment.setDescription(request.description() == null || request.description().isBlank()
                ? null : request.description().trim());
        assignment.setDueDate(request.dueDate());
        assignment.setPriority(request.priority() == null ? TaskPriority.MEDIUM : request.priority());
        assignment.setStatus(request.status() == null ? AssignmentStatus.PENDING : request.status());
    }

    private List<AssignmentResponse> toResponses(List<Assignment> assignments) {
        return assignments.stream().map(this::toResponse).toList();
    }

    private AssignmentResponse toResponse(Assignment assignment) {
        return AssignmentResponse.from(assignment, LocalDate.now());
    }

    private String normalizeQuery(String query) {
        return query == null || query.isBlank() ? null : query.trim();
    }
}
