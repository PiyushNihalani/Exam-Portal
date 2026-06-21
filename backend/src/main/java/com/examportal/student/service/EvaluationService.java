package com.examportal.student.service;

import com.examportal.admin.test.repository.TestQuestionRepository;
import com.examportal.domain.StudentAnswer;
import com.examportal.domain.StudentTest;
import com.examportal.domain.TestQuestion;
import com.examportal.student.repository.StudentAnswerRepository;
import com.examportal.student.repository.StudentTestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EvaluationService {

    private final StudentAnswerRepository studentAnswerRepository;
    private final StudentTestRepository   studentTestRepository;
    private final TestQuestionRepository  testQuestionRepository;

    @Transactional
    public void evaluate(StudentTest studentTest) {
        List<StudentAnswer> answers = studentAnswerRepository
                .findByStudentTestId(studentTest.getId());

        int totalScore = 0;
        int correct    = 0;

        for (StudentAnswer answer : answers) {
            TestQuestion tq = answer.getTestQuestion();
            boolean isCorrect = tq.getCorrectAnswer().equals(answer.getSelectedAnswer());
            int marksAwarded  = isCorrect ? tq.getMarks() : 0;

            answer.setIsCorrect(isCorrect);
            answer.setMarksAwarded(marksAwarded);
            studentAnswerRepository.save(answer);

            totalScore += marksAwarded;
            if (isCorrect) correct++;
        }

        studentTest.setScore(totalScore);
        studentTest.setCompleted(Boolean.TRUE);
        studentTest.setEndTime(LocalDateTime.now());
        studentTestRepository.save(studentTest);

        log.info("Evaluation complete for studentTest={}, score={}/{}, correct={}/{}",
                studentTest.getUuid(), totalScore, studentTest.getTest().getTotalMarks(),
                correct, answers.size());
    }
}
