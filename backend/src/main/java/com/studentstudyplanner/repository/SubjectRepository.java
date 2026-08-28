package com.studentstudyplanner.repository;

import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SubjectRepository extends JpaRepository<Subject, Long> {

    List<Subject> findByUserOrderByNameAsc(User user);

    List<Subject> findByUser(User user);

        @Query("""
                        select subject from Subject subject
                        where subject.user = :user
                            and (:query is null or lower(subject.name) like lower(concat('%', :query, '%'))
                                     or lower(coalesce(subject.code, '')) like lower(concat('%', :query, '%'))
                                     or lower(coalesce(subject.teacherName, '')) like lower(concat('%', :query, '%')))
                        order by subject.name asc
                        """)
        List<Subject> search(@Param("user") User user, @Param("query") String query);

    Optional<Subject> findByIdAndUser(Long id, User user);
}
