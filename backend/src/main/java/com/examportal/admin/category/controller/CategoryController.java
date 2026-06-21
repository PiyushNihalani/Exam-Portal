package com.examportal.admin.category.controller;

import com.examportal.admin.category.dto.CategoryRequest;
import com.examportal.admin.category.dto.CategoryResponse;
import com.examportal.admin.category.service.CategoryService;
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
@RequestMapping("/admin/categories")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Admin - Categories", description = "Category management")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    @Operation(summary = "Create a new category")
    public ResponseEntity<ApiResponse<CategoryResponse>> create(
            @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(categoryService.create(request), "Category created"));
    }

    @GetMapping
    @Operation(summary = "Get categories for admin management")
    public ResponseEntity<ApiResponse<Page<CategoryResponse>>> findAll(
            @RequestParam(defaultValue = "false") boolean activeOnly,
            @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.findAll(pageable, activeOnly)));
    }

    @GetMapping("/{uuid}")
    @Operation(summary = "Get category by UUID")
    public ResponseEntity<ApiResponse<CategoryResponse>> findByUuid(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.findByUuid(uuid)));
    }

    @PutMapping("/{uuid}")
    @Operation(summary = "Update a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> update(
            @PathVariable String uuid, @Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.update(uuid, request), "Category updated"));
    }

    @DeleteMapping("/{uuid}")
    @Operation(summary = "Soft delete a category")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable String uuid) {
        categoryService.delete(uuid);
        return ResponseEntity.ok(ApiResponse.successMessage("Category deleted"));
    }

    @PatchMapping("/{uuid}/activate")
    @Operation(summary = "Activate a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> activate(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.activate(uuid), "Category activated"));
    }

    @PatchMapping("/{uuid}/deactivate")
    @Operation(summary = "Deactivate a category")
    public ResponseEntity<ApiResponse<CategoryResponse>> deactivate(@PathVariable String uuid) {
        return ResponseEntity.ok(ApiResponse.success(categoryService.deactivate(uuid), "Category deactivated"));
    }
}
