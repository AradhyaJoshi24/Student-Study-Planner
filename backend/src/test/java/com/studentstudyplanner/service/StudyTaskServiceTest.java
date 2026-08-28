package com.studentstudyplanner.service;

import com.studentstudyplanner.dto.StudyTaskRequest;
import com.studentstudyplanner.dto.StudyTaskResponse;
import com.studentstudyplanner.entity.StudyTask;
import com.studentstudyplanner.entity.Subject;
import com.studentstudyplanner.entity.TaskPriority;
import com.studentstudyplanner.entity.TaskStatus;
import com.studentstudyplanner.entity.User;
import com.studentstudyplanner.repository.StudyTaskRepository;
import com.studentstudyplanner.repository.SubjectRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudyTaskServiceTest {

    @Mock
    private StudyTaskRepository taskRepository;

    @Mock
    private SubjectRepository subjectRepository;

    @InjectMocks
    private StudyTaskService taskService;

    @Test
    void completeMarksAnOwnedTaskAsCompleted() {
        User user = new User();
        Subject subject = new Subject();
        subject.setName("Java");
        StudyTask task = new StudyTask();
        task.setUser(user);
        task.setSubject(subject);
        task.setStatus(TaskStatus.PENDING);
        when(taskRepository.findByIdAndUser(7L, user)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        StudyTaskResponse response = taskService.complete(7L, user);

        assertThat(response.status()).isEqualTo(TaskStatus.COMPLETED);
        verify(taskRepository).save(task);
    }

    @Test
    void createRejectsSubjectOwnedByAnotherUser() {
        User user = new User();
        StudyTaskRequest request = new StudyTaskRequest(
                "Review collections", null, 99L, LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(10, 0), TaskPriority.HIGH,
                TaskStatus.PENDING, new BigDecimal("1.0"));
        when(subjectRepository.findByIdAndUser(99L, user)).thenReturn(Optional.empty());

        org.assertj.core.api.Assertions.assertThatThrownBy(() -> taskService.create(request, user))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Subject not found");
    }
}
