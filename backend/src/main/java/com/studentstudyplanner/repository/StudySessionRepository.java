package com.studentstudyplanner.repository;

import com.studentstudyplanner.entity.StudySession;
import com.studentstudyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface StudySessionRepository extends JpaRepository<StudySession, Long> {

    List<StudySession> findByUserOrderBySessionDateDesc(User user);

    List<StudySession> findByUserAndSessionDateBetween(User user, LocalDate startDate, LocalDate endDate);
}
