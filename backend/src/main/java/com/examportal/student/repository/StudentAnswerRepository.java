package com.examportal.student.repository;

import com.examportal.domain.StudentAnswer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentAnswerRepository extends JpaRepository<StudentAnswer, Long> {
    List<StudentAnswer> findByStudentTestId(Long studentTestId);

    @Query("SELECT COALESCE(SUM(sa.marksAwarded), 0) FROM StudentAnswer sa WHERE sa.studentTest.id = :studentTestId")
    Integer sumMarksAwarded(Long studentTestId);
}
