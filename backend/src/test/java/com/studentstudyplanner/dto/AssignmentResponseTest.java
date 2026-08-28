package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.Assignment;
import com.studentstudyplanner.entity.AssignmentStatus;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.TaskPriority;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class AssignmentResponseTest {

    @Test
    void calculatesDaysRemainingFromTheSuppliedDate() {
        Assignment assignment = new Assignment();
        Subject subject = new Subject();
        subject.setName("DBMS");
        assignment.setSubject(subject);
        assignment.setTitle("SQL practice");
        assignment.setDueDate(LocalDate.of(2026, 9, 1));
        assignment.setPriority(TaskPriority.MEDIUM);
        assignment.setStatus(AssignmentStatus.PENDING);

        AssignmentResponse response = AssignmentResponse.from(
                assignment, LocalDate.of(2026, 8, 29));

        assertThat(response.daysRemaining()).isEqualTo(3);
    }
}
