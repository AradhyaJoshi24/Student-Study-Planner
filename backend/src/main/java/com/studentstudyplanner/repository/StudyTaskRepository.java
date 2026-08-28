package com.studentstudyplanner.repository;

import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.TaskStatus;
import com.studentstudyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyTaskRepository extends JpaRepository<StudyTask, Long> {

    @Query("""
            select task from StudyTask task
            where task.user = :user
              and (:subjectId is null or task.subject.id = :subjectId)
              and (:priority is null or task.priority = :priority)
              and (:status is null or task.status = :status)
              and (:taskDate is null or task.taskDate = :taskDate)
                and (:query is null or lower(task.title) like lower(concat('%', :query, '%'))
                    or lower(coalesce(task.description, '')) like lower(concat('%', :query, '%')))
            order by task.taskDate asc, task.startTime asc
            """)
    List<StudyTask> search(@Param("user") User user,
                           @Param("subjectId") Long subjectId,
                           @Param("priority") TaskPriority priority,
                           @Param("status") TaskStatus status,
                           @Param("taskDate") LocalDate taskDate,
                           @Param("query") String query);

    List<StudyTask> findByUserAndTaskDateBetweenOrderByTaskDateAscStartTimeAsc(
        User user, LocalDate startDate, LocalDate endDate);

    List<StudyTask> findByUserAndTaskDateBetweenOrderByTaskDateAsc(
        User user, LocalDate startDate, LocalDate endDate);

    List<StudyTask> findByUser(User user);

    Optional<StudyTask> findByIdAndUser(Long id, User user);
}
