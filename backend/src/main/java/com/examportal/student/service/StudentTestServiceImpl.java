package com.examportal.student.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.examportal.admin.test.repository.TestQuestionRepository;
import com.examportal.admin.test.repository.TestRepository;
import com.examportal.admin.user.UserRepository;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.exception.ResourceNotFoundException;
import com.examportal.domain.AppUser;
import com.examportal.domain.StudentAnswer;
import com.examportal.domain.StudentTest;
import com.examportal.domain.Test;
import com.examportal.domain.TestQuestion;
import com.examportal.domain.enums.AnswerOption;
import com.examportal.student.dto.ActiveTestResponse;
import com.examportal.student.dto.PingRequest;
import com.examportal.student.dto.QuestionForStudent;
import com.examportal.student.dto.StartTestResponse;
import com.examportal.student.dto.SubmitTestRequest;
import com.examportal.student.dto.TestResultResponse;
import com.examportal.student.repository.StudentAnswerRepository;
import com.examportal.student.repository.StudentTestRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StudentTestServiceImpl implements StudentTestService {

    private final TestRepository          testRepository;
    private final TestQuestionRepository  testQuestionRepository;
    private final StudentTestRepository   studentTestRepository;
    private final StudentAnswerRepository studentAnswerRepository;
    private final UserRepository          userRepository;
    private final EvaluationService       evaluationService;

    @Override
    public Page<ActiveTestResponse> getAvailableTests(Long studentId, Pageable pageable) {
        return testRepository.findByActiveTrue(pageable).map(test -> {
            ActiveTestResponse r = new ActiveTestResponse();
            r.setUuid(test.getUuid());
            r.setName(test.getName());
            r.setDurationMinutes(test.getDurationMinutes());
            r.setTotalMarks(test.getTotalMarks());
            r.setQuestionCount((int) test.getTestQuestions().stream()
                    .filter(tq -> Boolean.TRUE.equals(tq.getActive())).count());

            studentTestRepository.findByStudentIdAndTestId(studentId, test.getId())
                    .ifPresentOrElse(st -> {
                        r.setStudentTestUuid(st.getUuid());
                        r.setStatus(Boolean.TRUE.equals(st.getCompleted()) ? "COMPLETED" : "IN_PROGRESS");
                        r.setScore(st.getScore());
                    }, () -> r.setStatus("NOT_STARTED"));
            return r;
        });
    }

    @Override
    @Transactional
    public StartTestResponse startTest(Long studentId, String testUuid) {
        Test test = testRepository.findByUuidAndActiveTrue(testUuid)
                .orElseThrow(() -> new ResourceNotFoundException("Test", testUuid));

        // Check existing attempt
        Optional<StudentTest> existing =
                studentTestRepository.findByStudentIdAndTestId(studentId, test.getId());

        if (existing.isPresent()) {
            return buildStartResponse(syncExpiredAttempt(existing.get()), test);
        }

        AppUser student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("User", studentId.toString()));

        StudentTest newAttempt = StudentTest.builder()
                .student(student)
                .test(test)
                .startTime(LocalDateTime.now())
                .completed(Boolean.FALSE)
                .score(0)
                .remainingTimeSeconds(test.getDurationMinutes() * 60)
                .build();

        try {
            return buildStartResponse(studentTestRepository.save(newAttempt), test);
        } catch (DataIntegrityViolationException ex) {
            log.warn("Duplicate student_test prevented for studentId={}, testId={}, resuming existing attempt",
                    studentId, test.getId());
            StudentTest resumed = studentTestRepository.findByStudentIdAndTestId(studentId, test.getId())
                    .orElseThrow(() -> ex);
            return buildStartResponse(syncExpiredAttempt(resumed), test);
        }
    }

    @Override
    @Transactional
    public void ping(Long studentId, String studentTestUuid, PingRequest request) {
        StudentTest st = findStudentTest(studentId, studentTestUuid);
        if (Boolean.TRUE.equals(st.getCompleted())) return;
        st.setRemainingTimeSeconds(request.getRemainingTimeSeconds());
        studentTestRepository.save(st);
    }

    @Override
    @Transactional
    public TestResultResponse submitTest(Long studentId, String studentTestUuid,
                                         SubmitTestRequest request) {
        StudentTest st = findStudentTest(studentId, studentTestUuid);

        if (Boolean.TRUE.equals(st.getCompleted())) {
            return buildResultResponse(st);
        }

        // Persist answers
        List<TestQuestion> tqs =
                testQuestionRepository.findByTestIdAndActiveTrue(st.getTest().getId());
        Map<String, TestQuestion> tqMap = new HashMap<>();
        tqs.forEach(tq -> tqMap.put(tq.getUuid(), tq));

        List<StudentAnswer> existingAnswers = studentAnswerRepository
                .findByStudentTestId(st.getId());
        Map<Long, StudentAnswer> existingMap = new HashMap<>();
        existingAnswers.forEach(a -> existingMap.put(a.getTestQuestion().getId(), a));

        for (SubmitTestRequest.AnswerEntry entry : request.getAnswers()) {
            TestQuestion tq = tqMap.get(entry.getTestQuestionUuid());
            if (tq == null) continue;

            StudentAnswer answer = existingMap.getOrDefault(
                    tq.getId(),
                    StudentAnswer.builder().studentTest(st).testQuestion(tq).build());

            answer.setSelectedAnswer(entry.getSelectedAnswer());
            studentAnswerRepository.save(answer);
        }

        evaluationService.evaluate(st);
        return buildResultResponse(st);
    }

    @Override
    public TestResultResponse getResult(Long studentId, String studentTestUuid) {
        StudentTest st = findStudentTestForResult(studentId, studentTestUuid);
        if (!Boolean.TRUE.equals(st.getCompleted())) {
            throw new BusinessRuleException("Test not yet submitted.");
        }
        return buildResultResponse(st);
    }

    // ── private helpers ───────────────────────────────────────────────────────

    private StudentTest findStudentTest(Long studentId, String uuid) {
        return studentTestRepository.findByUuidAndStudentId(uuid, studentId)
                .orElseThrow(() -> new ResourceNotFoundException("StudentTest", uuid));
    }

    private StudentTest findStudentTestForResult(Long studentId, String uuid) {
        Optional<StudentTest> byAttemptUuid = studentTestRepository.findByUuidAndStudentId(uuid, studentId);
        if (byAttemptUuid.isPresent()) {
            return byAttemptUuid.get();
        }

        return testRepository.findByUuid(uuid)
                .flatMap(test -> studentTestRepository.findByStudentIdAndTestId(studentId, test.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("StudentTest", uuid));
    }

    private StudentTest syncExpiredAttempt(StudentTest st) {
        if (Boolean.TRUE.equals(st.getCompleted())) {
            return st;
        }

        int remaining = calculateRemainingSeconds(st, st.getTest());
        if (remaining > 0) {
            if (!Objects.equals(st.getRemainingTimeSeconds(), remaining)) {
                st.setRemainingTimeSeconds(remaining);
                return studentTestRepository.save(st);
            }
            return st;
        }

        st.setRemainingTimeSeconds(0);
        studentTestRepository.save(st);
        evaluationService.evaluate(st);
        return st;
    }

    private int calculateRemainingSeconds(StudentTest st, Test test) {
        int savedRemaining = st.getRemainingTimeSeconds() != null
                ? st.getRemainingTimeSeconds()
                : test.getDurationMinutes() * 60;
        LocalDateTime anchor = st.getUpdatedAt() != null ? st.getUpdatedAt() : st.getStartTime();
        long elapsedSincePersist = anchor != null
                ? Math.max(0, Duration.between(anchor, LocalDateTime.now()).toSeconds())
                : 0;
        return (int) Math.max(0, savedRemaining - elapsedSincePersist);
    }

    private StartTestResponse buildStartResponse(StudentTest st, Test test) {
        List<TestQuestion> tqs = testQuestionRepository.findByTestIdAndActiveTrue(test.getId());

        Map<Long, AnswerOption> savedAnswers = new HashMap<>();
        studentAnswerRepository.findByStudentTestId(st.getId())
                .forEach(sa -> savedAnswers.put(sa.getTestQuestion().getId(), sa.getSelectedAnswer()));

        List<QuestionForStudent> questions = IntStream.range(0, tqs.size()).mapToObj(i -> {
            TestQuestion tq = tqs.get(i);
            QuestionForStudent q = new QuestionForStudent();
            q.setUuid(tq.getUuid());
            q.setQuestionNumber(i + 1);
            q.setQuestionText(tq.getQuestionText());
            q.setOptionA(tq.getOptionA());
            q.setOptionB(tq.getOptionB());
            q.setOptionC(tq.getOptionC());
            q.setOptionD(tq.getOptionD());
            q.setMarks(tq.getMarks());
            AnswerOption saved = savedAnswers.get(tq.getId());
            q.setSelectedAnswer(saved != null ? saved.name() : null);
            return q;
        }).toList();

        int remaining = Boolean.TRUE.equals(st.getCompleted())
                ? 0
                : calculateRemainingSeconds(st, test);

        StartTestResponse r = new StartTestResponse();
        r.setStudentTestUuid(st.getUuid());
        r.setTestName(test.getName());
        r.setDurationMinutes(test.getDurationMinutes());
        r.setStartTime(st.getStartTime());
        r.setRemainingTimeSeconds(remaining);
        r.setCompleted(Boolean.TRUE.equals(st.getCompleted()));
        r.setQuestions(questions);
        return r;
    }

    private TestResultResponse buildResultResponse(StudentTest st) {
        List<StudentAnswer> answers = studentAnswerRepository.findByStudentTestId(st.getId());

        List<TestResultResponse.AnswerDetail> details = answers.stream().map(sa -> {
            TestResultResponse.AnswerDetail d = new TestResultResponse.AnswerDetail();
            d.setQuestionText(sa.getTestQuestion().getQuestionText());
            d.setSelectedAnswer(sa.getSelectedAnswer() != null ? sa.getSelectedAnswer().name() : "NOT_ANSWERED");
            d.setCorrectAnswer(sa.getTestQuestion().getCorrectAnswer().name());
            d.setIsCorrect(sa.getIsCorrect());
            d.setMarksAwarded(sa.getMarksAwarded());
            return d;
        }).toList();

        long correctCount = answers.stream().filter(a -> Boolean.TRUE.equals(a.getIsCorrect())).count();

        TestResultResponse r = new TestResultResponse();
        r.setStudentTestUuid(st.getUuid());
        r.setTestName(st.getTest().getName());
        r.setScore(st.getScore());
        Integer totalMarks = testQuestionRepository.sumMarksByTestId(st.getTest().getId());
        r.setTotalMarks(totalMarks != null ? totalMarks : 0);
        r.setCorrectAnswers((int) correctCount);
        r.setTotalQuestions(answers.size());
        r.setStartTime(st.getStartTime());
        r.setEndTime(st.getEndTime());
        r.setAnswers(details);
        return r;
    }
}
