package com.examportal.admin.question.controller;

import com.examportal.admin.question.dto.QuestionRequest;
import com.examportal.admin.question.dto.QuestionResponse;
import com.examportal.admin.question.service.QuestionService;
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

@RestController
@RequestMapping("/admin/questions")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Questions", description = "Question bank management")
public class QuestionController {

    private final QuestionService questionService;

    @PostMapping
    @Operation(summary = "Create a new MCQ question")
    public ResponseEntity<ApiResponse<QuestionResponse>> create(
            @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(questionService.create(request), "Question created"));
    }

    @GetMapping
    @Operation(summary = "Get all questions (optionally filtered by categoryUuid)")
    public ResponseEntity<ApiResponse<Page<QuestionResponse>>> findAll(
            @RequestParam(required = false) String categoryUuid,
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(questionService.findAll(categoryUuid, pageable, activeOnly)));
    }

    @GetMapping("/{uuid}")
    public ResponseEntity<ApiResponse<QuestionResponse>> findByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(questionService.findByUuid(uuid)));
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<ApiResponse<QuestionResponse>> update(
            @PathVariable String uuid, @Valid @RequestBody QuestionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(questionService.update(uuid, request), "Question updated"));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String uuid) {
        questionService.delete(uuid);
        return ResponseEntity.ok(ApiResponse.successMessage("Question deleted"));
    }

    @PatchMapping("/{uuid}/activate")
    @Operation(summary = "Activate a question")
    public ResponseEntity<ApiResponse<QuestionResponse>> activate(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(questionService.activate(uuid), "Question activated"));
    }

    @PatchMapping("/{uuid}/deactivate")
    @Operation(summary = "Deactivate a question")
    public ResponseEntity<ApiResponse<QuestionResponse>> deactivate(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(questionService.deactivate(uuid), "Question deactivated"));
    }
}
