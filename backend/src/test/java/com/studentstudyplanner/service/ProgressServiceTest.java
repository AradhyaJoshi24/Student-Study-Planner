package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.ProgressResponse;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.StudySessionRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressServiceTest {

    @Mock
    private SubjectRepository subjectRepository;

    @Mock
    private StudySessionRepository sessionRepository;

    @InjectMocks
    private ProgressService progressService;

    @Test
    void calculatesOverallProgressFromSubjectHours() {
        User user = new User();
        Subject subject = new Subject();
        subject.setName("Operating Systems");
        subject.setPlannedHours(new BigDecimal("20"));
        subject.setCompletedHours(new BigDecimal("15"));
        when(subjectRepository.findByUserOrderByNameAsc(user)).thenReturn(List.of(subject));
        when(sessionRepository.findByUserOrderBySessionDateDesc(user)).thenReturn(List.of());

        ProgressResponse response = progressService.getProgress(user);

        assertThat(response.totalPlannedHours()).isEqualByComparingTo("20");
        assertThat(response.totalCompletedHours()).isEqualByComparingTo("15");
        assertThat(response.overallProgressPercentage()).isEqualByComparingTo("75.00");
    }
}
