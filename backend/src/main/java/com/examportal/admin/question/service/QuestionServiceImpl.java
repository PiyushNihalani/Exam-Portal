package com.examportal.admin.question.service;

import com.examportal.admin.category.repository.CategoryRepository;
import com.examportal.admin.question.dto.QuestionRequest;
import com.examportal.admin.question.dto.QuestionResponse;
import com.examportal.admin.question.mapper.QuestionMapper;
import com.examportal.admin.question.repository.QuestionRepository;
import com.examportal.admin.test.repository.TestQuestionRepository;
import com.examportal.admin.test.repository.TestRepository;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.exception.ResourceNotFoundException;
import com.examportal.domain.Category;
import com.examportal.domain.Question;
import com.examportal.domain.Test;
import com.examportal.domain.TestQuestion;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;
    private final CategoryRepository categoryRepository;
    private final QuestionMapper questionMapper;
    private final TestQuestionRepository testQuestionRepository;
    private final TestRepository testRepository;

    @Override
    @Transactional
    public QuestionResponse create(QuestionRequest request) {
        Category category = findCategoryByUuid(request.getCategoryUuid());
        Question question = Question.builder()
                .category(category)
                .questionText(request.getQuestionText())
                .optionA(request.getOptionA())
                .optionB(request.getOptionB())
                .optionC(request.getOptionC())
                .optionD(request.getOptionD())
                .correctAnswer(request.getCorrectAnswer())
                .build();
        return questionMapper.toResponse(questionRepository.save(question));
    }

    @Override
    @Transactional
    public QuestionResponse update(String uuid, QuestionRequest request) {
        Question question = findByUuidOrThrow(uuid);
        Category category = resolveCategoryForUpdate(question, request.getCategoryUuid());
        question.setCategory(category);
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectAnswer(request.getCorrectAnswer());
        return questionMapper.toResponse(questionRepository.save(question));
    }

    @Override
    @Transactional
    public void delete(String uuid) {
        Question question = findByUuidOrThrow(uuid);
        long linked = questionRepository.countLinkedActiveTests(question.getId());
        if (linked > 0) {
            throw new BusinessRuleException(
                "Cannot delete question linked to " + linked + " active test(s).");
        }
        question.setActive(Boolean.FALSE);
        questionRepository.save(question);
    }

    @Override
    @Transactional
    public QuestionResponse activate(String uuid) {
        Question question = findByUuidOrThrow(uuid);
        question.setActive(Boolean.TRUE);
        return questionMapper.toResponse(questionRepository.save(question));
    }

    @Override
    @Transactional
    public QuestionResponse deactivate(String uuid) {
        Question question = findByUuidOrThrow(uuid);
        question.setActive(Boolean.FALSE);

        List<TestQuestion> linkedQuestions = testQuestionRepository.findByQuestionIdAndActiveTrue(question.getId());
        Set<Test> affectedTests = new LinkedHashSet<>();
        linkedQuestions.forEach(tq -> {
            tq.setActive(Boolean.FALSE);
            affectedTests.add(tq.getTest());
        });

        questionRepository.save(question);
        testQuestionRepository.saveAll(linkedQuestions);
        refreshTestTotals(affectedTests);

        return questionMapper.toResponse(question);
    }

    @Override
    public QuestionResponse findByUuid(String uuid) {
        return questionMapper.toResponse(findByUuidOrThrow(uuid));
    }

    @Override
    public Page<QuestionResponse> findAll(String categoryUuid, Pageable pageable, boolean activeOnly) {
        if (StringUtils.hasText(categoryUuid)) {
            Page<Question> questions = activeOnly
                    ? questionRepository.findByActiveTrueAndCategoryUuid(categoryUuid, pageable)
                    : questionRepository.findByCategoryUuid(categoryUuid, pageable);
            return questions.map(questionMapper::toResponse);
        }
        Page<Question> questions = activeOnly
                ? questionRepository.findByActiveTrue(pageable)
                : questionRepository.findAll(pageable);
        return questions.map(questionMapper::toResponse);
    }

    private Question findByUuidOrThrow(String uuid) {
        return questionRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Question", uuid));
    }

    private Category findCategoryByUuid(String uuid) {
        return categoryRepository.findByUuidAndActiveTrue(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Category", uuid));
    }

    private Category resolveCategoryForUpdate(Question question, String categoryUuid) {
        if (question.getCategory() != null && question.getCategory().getUuid().equals(categoryUuid)) {
            return categoryRepository.findByUuid(categoryUuid)
                    .orElseThrow(() -> new ResourceNotFoundException("Category", categoryUuid));
        }
        return findCategoryByUuid(categoryUuid);
    }

    private void refreshTestTotals(Set<Test> affectedTests) {
        affectedTests.forEach(test -> {
            Integer total = testQuestionRepository.sumMarksByTestId(test.getId());
            test.setTotalMarks(total != null ? total : 0);
            testRepository.save(test);
        });
    }
}
