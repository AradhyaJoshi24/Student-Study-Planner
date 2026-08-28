package com.studentstudyplanner.repository;

import com.studentstudyplanner.entity.Exam;
import com.studentstudyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    @Query("""
            select exam from Exam exam
            where exam.user = :user
              and (:subjectId is null or exam.subject.id = :subjectId)
              and (:examDate is null or exam.examDate = :examDate)
                  and (:query is null or lower(exam.examName) like lower(concat('%', :query, '%'))
                    or lower(coalesce(exam.location, '')) like lower(concat('%', :query, '%')))
            order by exam.examDate asc, exam.examTime asc
            """)
    List<Exam> search(@Param("user") User user,
                      @Param("subjectId") Long subjectId,
                      @Param("examDate") LocalDate examDate,
                      @Param("query") String query);

    List<Exam> findByUserAndExamDateGreaterThanEqualOrderByExamDateAscExamTimeAsc(
            User user, LocalDate examDate);

        List<Exam> findByUserAndExamDateBetweenOrderByExamDateAscExamTimeAsc(
          User user, LocalDate startDate, LocalDate endDate);

        List<Exam> findByUser(User user);

    Optional<Exam> findByIdAndUser(Long id, User user);
}
