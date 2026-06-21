package com.examportal.admin.user;

import com.examportal.domain.AppUser;
import com.examportal.domain.enums.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUuid(String uuid);
    Optional<AppUser> findByEmailAndActiveTrue(String email);
    Optional<AppUser> findByUuidAndActiveTrue(String uuid);
    boolean existsByEmail(String email);
    boolean existsByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);
    Page<AppUser> findByRoleAndActiveTrue(UserRole role, Pageable pageable);
    long countByRoleAndActiveTrue(UserRole role);

    @Query(
        value = "SELECT * FROM app_user WHERE role = 'STUDENT'",
        countQuery = "SELECT COUNT(*) FROM app_user WHERE role = 'STUDENT'",
        nativeQuery = true
    )
    Page<AppUser> findStudents(Pageable pageable);

    @Query(
        value = "SELECT * FROM app_user WHERE role = 'STUDENT' AND active = true",
        countQuery = "SELECT COUNT(*) FROM app_user WHERE role = 'STUDENT' AND active = true",
        nativeQuery = true
    )
    Page<AppUser> findActiveStudents(Pageable pageable);
}
