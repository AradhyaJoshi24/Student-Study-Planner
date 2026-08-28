package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.ProgressResponse;
import com.studentstudyplanner.dto.StudySessionRequest;
import com.studentstudyplanner.dto.StudySessionResponse;
import com.studentstudyplanner.dto.SubjectProgressResponse;
import com.studentstudyplanner.entity.StudySession;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.StudySessionRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
public class ProgressService {

    private final SubjectRepository subjectRepository;
    private final StudySessionRepository sessionRepository;

    public ProgressService(SubjectRepository subjectRepository, StudySessionRepository sessionRepository) {
        this.subjectRepository = subjectRepository;
        this.sessionRepository = sessionRepository;
    }

    public ProgressResponse getProgress(User user) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate monthStart = today.withDayOfMonth(1);
        List<Subject> subjects = subjectRepository.findByUserOrderByNameAsc(user);
        List<StudySession> sessions = sessionRepository.findByUserOrderBySessionDateDesc(user);
        BigDecimal plannedHours = subjects.stream()
                .map(Subject::getPlannedHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal completedHours = subjects.stream()
                .map(Subject::getCompletedHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new ProgressResponse(
                today,
                plannedHours,
                completedHours,
                percentage(completedHours, plannedHours),
                sumHoursBetween(sessions, weekStart, today),
                sumHoursBetween(sessions, monthStart, today),
                subjects.stream().map(this::toSubjectProgress).toList()
        );
    }

    @Transactional
    public StudySessionResponse recordSession(StudySessionRequest request, User user) {
        Subject subject = subjectRepository.findByIdAndUser(request.subjectId(), user)
                .orElseThrow(() -> new IllegalArgumentException("Subject not found"));
        StudySession session = new StudySession();
        session.setUser(user);
        session.setSubject(subject);
        session.setSessionDate(request.sessionDate());
        session.setDurationHours(request.durationHours());
        session.setNotes(request.notes() == null || request.notes().isBlank()
                ? null : request.notes().trim());
        subject.setCompletedHours(subject.getCompletedHours().add(request.durationHours()));
        return StudySessionResponse.from(sessionRepository.save(session));
    }

    public List<StudySessionResponse> findSessions(User user) {
        return sessionRepository.findByUserOrderBySessionDateDesc(user).stream()
                .map(StudySessionResponse::from)
                .toList();
    }

    private SubjectProgressResponse toSubjectProgress(Subject subject) {
        return new SubjectProgressResponse(
                subject.getId(),
                subject.getName(),
                subject.getPlannedHours(),
                subject.getCompletedHours(),
                percentage(subject.getCompletedHours(), subject.getPlannedHours())
        );
    }

    private BigDecimal sumHoursBetween(List<StudySession> sessions, LocalDate startDate, LocalDate endDate) {
        return sessions.stream()
                .filter(session -> !session.getSessionDate().isBefore(startDate)
                        && !session.getSessionDate().isAfter(endDate))
                .map(StudySession::getDurationHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal percentage(BigDecimal completed, BigDecimal planned) {
        return planned.signum() == 0
                ? BigDecimal.ZERO
                : completed.multiply(BigDecimal.valueOf(100))
                        .divide(planned, 2, RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100));
    }
}
