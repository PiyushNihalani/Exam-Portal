package com.examportal.admin.user;

import com.examportal.admin.user.dto.StudentResponse;
import com.examportal.admin.user.dto.StudentUpdateRequest;
import com.examportal.auth.dto.RegisterStudentRequest;
import com.examportal.auth.service.AuthService;
import com.examportal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/students")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Students", description = "Admin student account management")
public class AdminUserController {

    private final AuthService authService;
    private final AdminUserService adminUserService;

    @GetMapping
    @Operation(summary = "Get students for admin management")
    public ResponseEntity<ApiResponse<Page<StudentResponse>>> findAll(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(adminUserService.findAll(pageable, activeOnly)));
    }

    @PostMapping
    @Operation(summary = "Admin creates a student account")
    public ResponseEntity<ApiResponse<Void>> createStudent(
            @Valid @RequestBody RegisterStudentRequest request) {
        return ResponseEntity.ok(authService.registerStudent(request));
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Admin updates a student account")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(
            @PathVariable String uuid,
            @Valid @RequestBody StudentUpdateRequest request) {
        return ResponseEntity.ok(ApiResponse.success(adminUserService.update(uuid, request), "Student updated"));
    }

    @PatchMapping("/{uuid}/activate")
    @Operation(summary = "Activate a student account")
    public ResponseEntity<ApiResponse<StudentResponse>> activateStudent(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(adminUserService.activate(uuid), "Student activated"));
    }

    @PatchMapping("/{uuid}/deactivate")
    @Operation(summary = "Deactivate a student account")
    public ResponseEntity<ApiResponse<StudentResponse>> deactivateStudent(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(adminUserService.deactivate(uuid), "Student deactivated"));
    }
}
