package com.examportal.admin.test.repository;

import com.examportal.domain.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TestRepository extends JpaRepository<Test, Long> {
    Optional<Test> findByUuid(String uuid);
    Optional<Test> findByUuidAndActiveTrue(String uuid);
    Page<Test> findByActiveTrue(Pageable pageable);
    long countByActiveTrue();
}
