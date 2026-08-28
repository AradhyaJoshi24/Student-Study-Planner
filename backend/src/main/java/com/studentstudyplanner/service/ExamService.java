package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.ExamRequest;
import com.studentstudyplanner.dto.ExamResponse;
import com.studentstudyplanner.entity.Exam;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.ExamRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final SubjectRepository subjectRepository;

    public ExamService(ExamRepository examRepository, SubjectRepository subjectRepository) {
        this.examRepository = examRepository;
        this.subjectRepository = subjectRepository;
    }

    public List<ExamResponse> search(User user, Long subjectId, LocalDate examDate, String query) {
        return toResponses(examRepository.search(user, subjectId, examDate, normalizeQuery(query)));
    }

    public List<ExamResponse> upcoming(User user) {
        return toResponses(examRepository
                .findByUserAndExamDateGreaterThanEqualOrderByExamDateAscExamTimeAsc(
                        user, LocalDate.now()));
    }

    public ExamResponse create(ExamRequest request, User user) {
        Exam exam = new Exam();
        exam.setUser(user);
        applyRequest(exam, request, user);
        return toResponse(examRepository.save(exam));
    }

    public ExamResponse update(Long id, ExamRequest request, User user) {
        Exam exam = findOwnedExam(id, user);
        applyRequest(exam, request, user);
        return toResponse(examRepository.save(exam));
    }

    public void delete(Long id, User user) {
        examRepository.delete(findOwnedExam(id, user));
    }

    private Exam findOwnedExam(Long id, User user) {
        return examRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found"));
    }

    private void applyRequest(Exam exam, ExamRequest request, User user) {
        Subject subject = subjectRepository.findByIdAndUser(request.subjectId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Subject not found"));

        exam.setSubject(subject);
        exam.setExamName(request.examName().trim());
        exam.setExamDate(request.examDate());
        exam.setExamTime(request.examTime());
        exam.setLocation(request.location() == null || request.location().isBlank()
                ? null : request.location().trim());
        exam.setPreparationPercentage(request.preparationPercentage() == null
                ? 0 : request.preparationPercentage());
    }

    private List<ExamResponse> toResponses(List<Exam> exams) {
        return exams.stream().map(this::toResponse).toList();
    }

    private ExamResponse toResponse(Exam exam) {
        return ExamResponse.from(exam, LocalDate.now());
    }

    private String normalizeQuery(String query) {
        return query == null || query.isBlank() ? null : query.trim();
    }
}
