package com.examportal.admin.test.service;

import com.examportal.admin.question.repository.QuestionRepository;
import com.examportal.admin.test.dto.*;
import com.examportal.admin.test.mapper.TestMapper;
import com.examportal.admin.test.repository.TestQuestionRepository;
import com.examportal.admin.test.repository.TestRepository;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.exception.ResourceNotFoundException;
import com.examportal.domain.Question;
import com.examportal.domain.Test;
import com.examportal.domain.TestQuestion;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TestServiceImpl implements TestService {

    private final TestRepository testRepository;
    private final TestQuestionRepository testQuestionRepository;
    private final QuestionRepository questionRepository;
    private final TestMapper testMapper;

    @Override
    @Transactional
    public TestResponse create(TestRequest request) {
        Test test = Test.builder()
                .name(request.getName())
                .durationMinutes(request.getDurationMinutes())
                .totalMarks(0)
                .build();
        return testMapper.toResponse(testRepository.save(test));
    }

    @Override
    @Transactional
    public TestResponse update(String uuid, TestRequest request) {
        Test test = findByUuidOrThrow(uuid);
        test.setName(request.getName());
        test.setDurationMinutes(request.getDurationMinutes());
        return testMapper.toResponse(testRepository.save(test));
    }

    @Override
    @Transactional
    public void delete(String uuid) {
        Test test = findByUuidOrThrow(uuid);
        test.setActive(Boolean.FALSE);
        testRepository.save(test);
    }

    @Override
    public TestResponse findByUuid(String uuid) {
        return testMapper.toResponse(findByUuidOrThrow(uuid));
    }

    @Override
    public Page<TestResponse> findAll(Pageable pageable, boolean activeOnly) {
        Page<Test> tests = activeOnly
                ? testRepository.findByActiveTrue(pageable)
                : testRepository.findAll(pageable);
        return tests.map(testMapper::toResponse);
    }

    @Override
    @Transactional
    public TestQuestionResponse addQuestion(String testUuid, AddQuestionRequest request) {
        Test test = findByUuidOrThrow(testUuid);
        Question question = questionRepository.findByUuidAndActiveTrue(request.getQuestionUuid())
                .orElseThrow(() -> new ResourceNotFoundException("Question", request.getQuestionUuid()));

        TestQuestion saved;
        TestQuestion existingLink = testQuestionRepository
                .findByTestIdAndQuestionId(test.getId(), question.getId())
                .orElse(null);

        if (existingLink != null) {
            if (Boolean.TRUE.equals(existingLink.getActive())) {
                throw new BusinessRuleException("Question is already added to this test");
            }
            existingLink.setActive(Boolean.TRUE);
            existingLink.setQuestionText(question.getQuestionText());
            existingLink.setOptionA(question.getOptionA());
            existingLink.setOptionB(question.getOptionB());
            existingLink.setOptionC(question.getOptionC());
            existingLink.setOptionD(question.getOptionD());
            existingLink.setCorrectAnswer(question.getCorrectAnswer());
            existingLink.setMarks(request.getMarks());
            saved = testQuestionRepository.save(existingLink);
        } else {
            // Snapshot: copy all question content at link time
            TestQuestion tq = TestQuestion.builder()
                    .test(test)
                    .question(question)
                    .questionText(question.getQuestionText())
                    .optionA(question.getOptionA())
                    .optionB(question.getOptionB())
                    .optionC(question.getOptionC())
                    .optionD(question.getOptionD())
                    .correctAnswer(question.getCorrectAnswer())
                    .marks(request.getMarks())
                    .build();
            saved = testQuestionRepository.save(tq);
        }

        // Update total marks
        Integer total = testQuestionRepository.sumMarksByTestId(test.getId());
        test.setTotalMarks(total != null ? total : 0);
        testRepository.save(test);

        return testMapper.toQuestionResponse(saved);
    }

    @Override
    @Transactional
    public void removeQuestion(String testUuid, String questionUuid) {
        Test test = findByUuidOrThrow(testUuid);
        TestQuestion tq = testQuestionRepository.findByUuidAndActiveTrue(questionUuid)
                .orElseThrow(() -> new ResourceNotFoundException("TestQuestion", questionUuid));
        tq.setActive(Boolean.FALSE);
        testQuestionRepository.save(tq);

        Integer total = testQuestionRepository.sumMarksByTestId(test.getId());
        test.setTotalMarks(total != null ? total : 0);
        testRepository.save(test);
    }

    @Override
    public List<TestQuestionResponse> getQuestions(String testUuid) {
        Test test = findByUuidOrThrow(testUuid);
        return testQuestionRepository.findByTestIdAndActiveTrue(test.getId())
                .stream().map(testMapper::toQuestionResponse).toList();
    }

    @Override
    @Transactional
    public TestResponse activate(String uuid) {
        Test test = findByUuidOrThrow(uuid);
        test.setActive(Boolean.TRUE);
        return testMapper.toResponse(testRepository.save(test));
    }

    @Override
    @Transactional
    public TestResponse deactivate(String uuid) {
        Test test = findByUuidOrThrow(uuid);
        test.setActive(Boolean.FALSE);
        return testMapper.toResponse(testRepository.save(test));
    }

    private Test findByUuidOrThrow(String uuid) {
        return testRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Test", uuid));
    }
}
