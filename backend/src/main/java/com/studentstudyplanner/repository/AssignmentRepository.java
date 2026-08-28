package com.studentstudyplanner.repository;

import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    @Query("""
            select assignment from Assignment assignment
            where assignment.user = :user
              and (:subjectId is null or assignment.subject.id = :subjectId)
              and (:priority is null or assignment.priority = :priority)
              and (:status is null or assignment.status = :status)
                  and (:query is null or lower(assignment.title) like lower(concat('%', :query, '%'))
                    or lower(coalesce(assignment.description, '')) like lower(concat('%', :query, '%')))
            order by assignment.dueDate asc
            """)
    List<Assignment> search(@Param("user") User user,
                            @Param("subjectId") Long subjectId,
                            @Param("priority") TaskPriority priority,
                            @Param("status") AssignmentStatus status,
                            @Param("query") String query);

    List<Assignment> findByUserAndDueDateGreaterThanEqualAndStatusNotOrderByDueDateAsc(
            User user, LocalDate dueDate, AssignmentStatus status);

        List<Assignment> findByUserAndDueDateBetweenOrderByDueDateAsc(
          User user, LocalDate startDate, LocalDate endDate);

        List<Assignment> findByUser(User user);

    Optional<Assignment> findByIdAndUser(Long id, User user);
}
