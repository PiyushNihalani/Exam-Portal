package com.examportal.admin.test.controller;

import com.examportal.admin.test.dto.*;
import com.examportal.admin.test.service.TestService;
import com.examportal.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/tests")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Tests", description = "Test management")
public class TestController {

    private final TestService testService;

    @PostMapping
    @Operation(summary = "Create a new test")
    public ResponseEntity<ApiResponse<TestResponse>> create(@Valid @RequestBody TestRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(testService.create(request), "Test created"));
    }

    @GetMapping
    @Operation(summary = "Get all tests")
    public ResponseEntity<ApiResponse<Page<TestResponse>>> findAll(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(testService.findAll(pageable, activeOnly)));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<ApiResponse<TestResponse>> findByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(testService.findByUuid(uuid)));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<ApiResponse<TestResponse>> update(
            @PathVariable String uuid, @Valid @RequestBody TestRequest request) {
        return ResponseEntity.ok(ApiResponse.success(testService.update(uuid, request), "Test updated"));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String uuid) {
        testService.delete(uuid);
        return ResponseEntity.ok(ApiResponse.successMessage("Test deleted"));
    }

    @PostMapping("/{uuid}/questions")
    @Operation(summary = "Add a question to a test (creates snapshot)")
    public ResponseEntity<ApiResponse<TestQuestionResponse>> addQuestion(
            @PathVariable String uuid, @Valid @RequestBody AddQuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(testService.addQuestion(uuid, request), "Question added to test"));
    }

    @DeleteMapping("/{testUuid}/questions/{questionUuid}")
    @Operation(summary = "Remove a question from a test")
    public ResponseEntity<ApiResponse<Void>> removeQuestion(
            @PathVariable String testUuid, @PathVariable String questionUuid) {
        testService.removeQuestion(testUuid, questionUuid);
        return ResponseEntity.ok(ApiResponse.successMessage("Question removed from test"));
    }

    @GetMapping("/{uuid}/questions")
    @Operation(summary = "Get all questions in a test")
    public ResponseEntity<ApiResponse<List<TestQuestionResponse>>> getQuestions(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(testService.getQuestions(uuid)));
    }

    @PatchMapping("/{uuid}/activate")
    @Operation(summary = "Activate a test (make visible to students)")
    public ResponseEntity<ApiResponse<TestResponse>> activate(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(testService.activate(uuid), "Test activated"));
    }

    @PatchMapping("/{uuid}/deactivate")
    @Operation(summary = "Deactivate a test")
    public ResponseEntity<ApiResponse<TestResponse>> deactivate(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(testService.deactivate(uuid), "Test deactivated"));
    }
}
