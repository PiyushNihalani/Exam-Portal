package com.examportal.student.controller;

import com.examportal.auth.security.UserPrincipal;
import com.examportal.common.response.ApiResponse;
import com.examportal.student.dto.*;
import com.examportal.student.service.StudentTestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/student/tests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "Student - Tests", description = "Student test-taking flow")
public class StudentTestController {

    private final StudentTestService studentTestService;

    @GetMapping
    @Operation(summary = "Get all available active tests with attempt status")
    public ResponseEntity<ApiResponse<Page<ActiveTestResponse>>> getAvailableTests(
            @AuthenticationPrincipal UserPrincipal principal,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
                studentTestService.getAvailableTests(principal.getId(), pageable)));
    }

    @PostMapping("/{testUuid}/start")
    @Operation(summary = "Start or resume a test")
    public ResponseEntity<ApiResponse<StartTestResponse>> startTest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String testUuid) {
        return ResponseEntity.ok(ApiResponse.success(
                studentTestService.startTest(principal.getId(), testUuid)));
    }

    @PatchMapping("/{studentTestUuid}/ping")
    @Operation(summary = "Persist remaining time (called every 30s by frontend)")
    public ResponseEntity<ApiResponse<Void>> ping(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String studentTestUuid,
            @Valid @RequestBody PingRequest request) {
        studentTestService.ping(principal.getId(), studentTestUuid, request);
        return ResponseEntity.ok(ApiResponse.successMessage("Ping received"));
    }

    @PostMapping("/{studentTestUuid}/submit")
    @Operation(summary = "Submit test answers — triggers auto-evaluation")
    public ResponseEntity<ApiResponse<TestResultResponse>> submitTest(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String studentTestUuid,
            @Valid @RequestBody SubmitTestRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                studentTestService.submitTest(principal.getId(), studentTestUuid, request),
                "Test submitted successfully"));
    }

    @GetMapping("/{studentTestUuid}/result")
    @Operation(summary = "Get result for a completed test")
    public ResponseEntity<ApiResponse<TestResultResponse>> getResult(
            @AuthenticationPrincipal UserPrincipal principal,
            @PathVariable String studentTestUuid) {
        return ResponseEntity.ok(ApiResponse.success(
                studentTestService.getResult(principal.getId(), studentTestUuid)));
    }
}
