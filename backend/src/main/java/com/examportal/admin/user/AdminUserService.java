package com.examportal.admin.user;

import com.examportal.admin.user.dto.StudentResponse;
import com.examportal.admin.user.dto.StudentUpdateRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface AdminUserService {
    Page<StudentResponse> findAll(Pageable pageable, boolean activeOnly);
    StudentResponse update(String uuid, StudentUpdateRequest request);
    StudentResponse activate(String uuid);
    StudentResponse deactivate(String uuid);
}
