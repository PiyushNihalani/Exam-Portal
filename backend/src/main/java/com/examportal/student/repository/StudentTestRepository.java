package com.examportal.student.repository;

import com.examportal.domain.StudentTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentTestRepository extends JpaRepository<StudentTest, Long> {

    Optional<StudentTest> findByStudentIdAndTestId(Long studentId, Long testId);
    Optional<StudentTest> findByUuidAndStudentId(String uuid, Long studentId);
    Page<StudentTest>     findByStudentId(Long studentId, Pageable pageable);
    List<StudentTest>     findByTestIdAndCompleted(Long testId, boolean completed);

    @Query("SELECT COUNT(DISTINCT st.test.id) FROM StudentTest st WHERE st.completed = false")
    long countDistinctActiveTests();

    long countByCompletedTrue();

    @Query("SELECT st FROM StudentTest st " +
           "JOIN FETCH st.student " +
           "JOIN FETCH st.test " +
           "WHERE st.test.uuid = :testUuid")
    List<StudentTest> findByTestUuid(@Param("testUuid") String testUuid);
}
