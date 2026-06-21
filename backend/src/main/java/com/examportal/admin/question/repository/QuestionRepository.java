package com.examportal.admin.question.repository;

import com.examportal.domain.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long>,
        JpaSpecificationExecutor<Question> {

    Optional<Question> findByUuid(String uuid);
    Optional<Question> findByUuidAndActiveTrue(String uuid);
    Page<Question>     findByCategoryUuid(String categoryUuid, Pageable pageable);
    Page<Question>     findByActiveTrueAndCategoryUuid(String categoryUuid, Pageable pageable);
    Page<Question>     findByActiveTrue(Pageable pageable);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.category.id = :categoryId AND q.active = true")
    long countByCategoryIdAndActiveTrue(@Param("categoryId") Long categoryId);

    @Query("SELECT COUNT(tq) FROM TestQuestion tq WHERE tq.question.id = :questionId AND tq.active = true")
    long countLinkedActiveTests(@Param("questionId") Long questionId);

    List<Question> findByCategoryIdAndActiveTrue(Long categoryId);

    long countByActiveTrue();
}
