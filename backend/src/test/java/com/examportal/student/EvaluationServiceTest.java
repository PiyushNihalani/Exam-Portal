package com.examportal.student;

import com.examportal.admin.test.repository.TestQuestionRepository;
import com.examportal.domain.*;
import com.examportal.domain.enums.AnswerOption;
import com.examportal.student.repository.StudentAnswerRepository;
import com.examportal.student.repository.StudentTestRepository;
import com.examportal.student.service.EvaluationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EvaluationService Tests")
class EvaluationServiceTest {

    @Mock private StudentAnswerRepository studentAnswerRepository;
    @Mock private StudentTestRepository   studentTestRepository;
    @Mock private TestQuestionRepository  testQuestionRepository;

    @InjectMocks private EvaluationService evaluationService;

    private StudentTest studentTest;
    private com.examportal.domain.Test test;

    @BeforeEach
    void setUp() {
        test = new com.examportal.domain.Test();
        test.setId(1L);
        test.setName("Java Quiz");
        test.setDurationMinutes(30);
        test.setTotalMarks(10);
        test.setActive(true);

        AppUser student = new AppUser();
        student.setId(1L);
        student.setName("Test Student");

        studentTest = new StudentTest();
        studentTest.setId(1L);
        studentTest.setUuid("test-uuid");
        studentTest.setStudent(student);
        studentTest.setTest(test);
        studentTest.setStartTime(LocalDateTime.now().minusMinutes(10));
        studentTest.setCompleted(false);
        studentTest.setScore(0);
    }

    private TestQuestion makeTestQuestion(String uuid, AnswerOption correct, int marks) {
        TestQuestion tq = new TestQuestion();
        tq.setId(Long.parseLong(uuid.replace("tq", "")));
        tq.setUuid(uuid);
        tq.setCorrectAnswer(correct);
        tq.setMarks(marks);
        tq.setQuestionText("Sample question " + uuid);
        return tq;
    }

    private StudentAnswer makeAnswer(TestQuestion tq, AnswerOption selected) {
        StudentAnswer sa = new StudentAnswer();
        sa.setTestQuestion(tq);
        sa.setStudentTest(studentTest);
        sa.setSelectedAnswer(selected);
        sa.setIsCorrect(false);
        sa.setMarksAwarded(0);
        return sa;
    }

    @Test
    @DisplayName("All correct answers → score equals total marks")
    void evaluate_allCorrect_scoreEqualsTotalMarks() {
        TestQuestion tq1 = makeTestQuestion("tq1", AnswerOption.OPTION_A, 5);
        TestQuestion tq2 = makeTestQuestion("tq2", AnswerOption.OPTION_B, 5);

        List<StudentAnswer> answers = List.of(
            makeAnswer(tq1, AnswerOption.OPTION_A),
            makeAnswer(tq2, AnswerOption.OPTION_B)
        );

        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(answers);
        when(studentAnswerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        assertThat(studentTest.getScore()).isEqualTo(10);
        assertThat(studentTest.getCompleted()).isTrue();
        assertThat(studentTest.getEndTime()).isNotNull();
        verify(studentTestRepository, times(1)).save(studentTest);
    }

    @Test
    @DisplayName("All wrong answers → score is zero")
    void evaluate_allWrong_scoreIsZero() {
        TestQuestion tq1 = makeTestQuestion("tq1", AnswerOption.OPTION_A, 5);
        TestQuestion tq2 = makeTestQuestion("tq2", AnswerOption.OPTION_B, 5);

        List<StudentAnswer> answers = List.of(
            makeAnswer(tq1, AnswerOption.OPTION_C),
            makeAnswer(tq2, AnswerOption.OPTION_D)
        );

        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(answers);
        when(studentAnswerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        assertThat(studentTest.getScore()).isEqualTo(0);
        assertThat(studentTest.getCompleted()).isTrue();
    }

    @Test
    @DisplayName("Partial correct → score is sum of correct marks only")
    void evaluate_partialCorrect_scoreIsSumOfCorrectMarks() {
        TestQuestion tq1 = makeTestQuestion("tq1", AnswerOption.OPTION_A, 3);
        TestQuestion tq2 = makeTestQuestion("tq2", AnswerOption.OPTION_B, 4);
        TestQuestion tq3 = makeTestQuestion("tq3", AnswerOption.OPTION_C, 3);

        List<StudentAnswer> answers = List.of(
            makeAnswer(tq1, AnswerOption.OPTION_A),  // correct  → 3
            makeAnswer(tq2, AnswerOption.OPTION_D),  // wrong    → 0
            makeAnswer(tq3, AnswerOption.OPTION_C)   // correct  → 3
        );

        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(answers);
        when(studentAnswerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        assertThat(studentTest.getScore()).isEqualTo(6);
    }

    @Test
    @DisplayName("No answers submitted → score is zero, completed is true")
    void evaluate_noAnswers_scoreIsZero() {
        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(List.of());
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        assertThat(studentTest.getScore()).isEqualTo(0);
        assertThat(studentTest.getCompleted()).isTrue();
    }

    @Test
    @DisplayName("Correct answers have isCorrect=true and marksAwarded set")
    void evaluate_correctAnswer_setsIsCorrectAndMarks() {
        TestQuestion tq1 = makeTestQuestion("tq1", AnswerOption.OPTION_B, 5);
        StudentAnswer answer = makeAnswer(tq1, AnswerOption.OPTION_B);

        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(List.of(answer));
        when(studentAnswerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        assertThat(answer.getIsCorrect()).isTrue();
        assertThat(answer.getMarksAwarded()).isEqualTo(5);
    }

    @Test
    @DisplayName("Wrong answers have isCorrect=false and marksAwarded=0")
    void evaluate_wrongAnswer_setsIsCorrectFalseAndZeroMarks() {
        TestQuestion tq1 = makeTestQuestion("tq1", AnswerOption.OPTION_A, 5);
        StudentAnswer answer = makeAnswer(tq1, AnswerOption.OPTION_C);

        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(List.of(answer));
        when(studentAnswerRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        assertThat(answer.getIsCorrect()).isFalse();
        assertThat(answer.getMarksAwarded()).isEqualTo(0);
    }

    @Test
    @DisplayName("endTime is set after evaluation")
    void evaluate_setsEndTime() {
        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(List.of());
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        LocalDateTime before = LocalDateTime.now();
        evaluationService.evaluate(studentTest);
        LocalDateTime after = LocalDateTime.now();

        assertThat(studentTest.getEndTime()).isNotNull();
        assertThat(studentTest.getEndTime()).isAfterOrEqualTo(before);
        assertThat(studentTest.getEndTime()).isBeforeOrEqualTo(after);
    }

    @Test
    @DisplayName("save is called exactly once on studentTest")
    void evaluate_savesStudentTestOnce() {
        when(studentAnswerRepository.findByStudentTestId(1L)).thenReturn(List.of());
        when(studentTestRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        evaluationService.evaluate(studentTest);

        verify(studentTestRepository, times(1)).save(studentTest);
    }
}
