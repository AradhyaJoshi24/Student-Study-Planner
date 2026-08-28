package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.SubjectRequest;
import com.studentstudyplanner.dto.SubjectResponse;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SubjectService {

    private final SubjectRepository subjectRepository;

    public SubjectService(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    public List<SubjectResponse> findAll(User user) {
        return subjectRepository.findByUserOrderByNameAsc(user).stream()
                .map(SubjectResponse::from)
                .toList();
    }

    public List<SubjectResponse> search(User user, String query) {
        return subjectRepository.search(user, normalizeQuery(query)).stream()
                .map(SubjectResponse::from)
                .toList();
    }

    public SubjectResponse create(SubjectRequest request, User user) {
        Subject subject = new Subject();
        subject.setUser(user);
        applyRequest(subject, request);
        return SubjectResponse.from(subjectRepository.save(subject));
    }

    public SubjectResponse update(Long id, SubjectRequest request, User user) {
        Subject subject = findOwnedSubject(id, user);
        applyRequest(subject, request);
        return SubjectResponse.from(subjectRepository.save(subject));
    }

    public void delete(Long id, User user) {
        subjectRepository.delete(findOwnedSubject(id, user));
    }

    private Subject findOwnedSubject(Long id, User user) {
        return subjectRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Subject not found"));
    }

    private void applyRequest(Subject subject, SubjectRequest request) {
        BigDecimal plannedHours = defaultHours(request.plannedHours());
        BigDecimal completedHours = defaultHours(request.completedHours());
        if (completedHours.compareTo(plannedHours) > 0) {
            throw new IllegalArgumentException("Completed hours cannot exceed planned hours");
        }

        subject.setName(request.name().trim());
        subject.setCode(normalizeOptional(request.code()));
        subject.setDescription(normalizeOptional(request.description()));
        subject.setTeacherName(normalizeOptional(request.teacherName()));
        subject.setPlannedHours(plannedHours);
        subject.setCompletedHours(completedHours);
    }

    private BigDecimal defaultHours(BigDecimal hours) {
        return hours == null ? BigDecimal.ZERO : hours;
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private String normalizeQuery(String query) {
        return query == null || query.isBlank() ? null : query.trim();
    }
}
