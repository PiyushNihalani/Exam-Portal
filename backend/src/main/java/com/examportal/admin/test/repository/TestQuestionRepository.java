package com.examportal.admin.test.repository;

import com.examportal.domain.TestQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestQuestionRepository extends JpaRepository<TestQuestion, Long> {
    List<TestQuestion> findByTestIdAndActiveTrue(Long testId);
    List<TestQuestion> findByQuestionIdAndActiveTrue(Long questionId);
    Optional<TestQuestion> findByTestIdAndQuestionId(Long testId, Long questionId);
    Optional<TestQuestion> findByUuidAndActiveTrue(String uuid);
    boolean existsByTestIdAndQuestionIdAndActiveTrue(Long testId, Long questionId);

    @Query("SELECT COALESCE(SUM(tq.marks), 0) FROM TestQuestion tq WHERE tq.test.id = :testId AND tq.active = true")
    Integer sumMarksByTestId(Long testId);
}
