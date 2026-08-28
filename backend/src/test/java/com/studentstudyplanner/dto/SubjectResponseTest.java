package com.studentstudyplanner.dto;

import com.studentstudyplanner.entity.Subject;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SubjectResponseTest {

    @Test
    void calculatesProgressFromPlannedAndCompletedHours() {
        Subject subject = new Subject();
        subject.setName("Data Structures");
        subject.setPlannedHours(new BigDecimal("30"));
        subject.setCompletedHours(new BigDecimal("18"));

        SubjectResponse response = SubjectResponse.from(subject);

        assertThat(response.progressPercentage()).isEqualByComparingTo("60.00");
    }

    @Test
    void returnsZeroProgressWhenNoHoursArePlanned() {
        Subject subject = new Subject();
        subject.setName("Java");
        subject.setPlannedHours(BigDecimal.ZERO);
        subject.setCompletedHours(BigDecimal.ZERO);

        SubjectResponse response = SubjectResponse.from(subject);

        assertThat(response.progressPercentage()).isEqualByComparingTo(BigDecimal.ZERO);
    }
}
