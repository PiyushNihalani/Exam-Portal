package com.examportal.admin.dashboard.service;

import com.examportal.admin.category.repository.CategoryRepository;
import com.examportal.admin.dashboard.dto.DashboardResponse;
import com.examportal.admin.question.repository.QuestionRepository;
import com.examportal.admin.test.repository.TestRepository;
import com.examportal.admin.user.UserRepository;
import com.examportal.domain.enums.UserRole;
import com.examportal.student.repository.StudentTestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final TestRepository        testRepository;
    private final QuestionRepository    questionRepository;
    private final CategoryRepository    categoryRepository;
    private final UserRepository        userRepository;
    private final StudentTestRepository studentTestRepository;

    @Override
    public DashboardResponse getSummary() {
        return DashboardResponse.builder()
                .totalTests(testRepository.countByActiveTrue())
                .activeTests(testRepository.countByActiveTrue())
                .totalQuestions(questionRepository.countByActiveTrue())
                .totalStudents(userRepository.countByRoleAndActiveTrue(UserRole.STUDENT))
                .totalCategories(categoryRepository.countByActiveTrue())
                .totalAttempts(studentTestRepository.countByCompletedTrue())
                .build();
    }
}
