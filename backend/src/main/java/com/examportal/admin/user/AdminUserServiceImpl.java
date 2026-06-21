package com.examportal.admin.user;

import com.examportal.admin.user.dto.StudentResponse;
import com.examportal.admin.user.dto.StudentUpdateRequest;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.exception.ResourceNotFoundException;
import com.examportal.domain.AppUser;
import com.examportal.domain.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserServiceImpl implements AdminUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<StudentResponse> findAll(Pageable pageable, boolean activeOnly) {
        Page<AppUser> students = activeOnly
                ? userRepository.findActiveStudents(pageable)
                : userRepository.findStudents(pageable);
        return students.map(this::toResponse);
    }

    @Override
    @Transactional
    public StudentResponse update(String uuid, StudentUpdateRequest request) {
        AppUser student = findStudentByUuid(uuid);
        if (userRepository.existsByEmailIgnoreCaseAndIdNot(request.getEmail(), student.getId())) {
            throw new BusinessRuleException("Email already in use: " + request.getEmail());
        }

        student.setName(request.getName());
        student.setEmail(request.getEmail());
        if (StringUtils.hasText(request.getPassword())) {
            student.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return toResponse(userRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse activate(String uuid) {
        AppUser student = findStudentByUuid(uuid);
        student.setActive(Boolean.TRUE);
        return toResponse(userRepository.save(student));
    }

    @Override
    @Transactional
    public StudentResponse deactivate(String uuid) {
        AppUser student = findStudentByUuid(uuid);
        student.setActive(Boolean.FALSE);
        return toResponse(userRepository.save(student));
    }

    private AppUser findStudentByUuid(String uuid) {
        AppUser user = userRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Student", uuid));
        if (user.getRole() != UserRole.STUDENT) {
            throw new ResourceNotFoundException("Student", uuid);
        }
        return user;
    }

    private StudentResponse toResponse(AppUser user) {
        StudentResponse response = new StudentResponse();
        response.setUuid(user.getUuid());
        response.setName(user.getName());
        response.setEmail(user.getEmail());
        response.setActive(user.getActive());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }
}
