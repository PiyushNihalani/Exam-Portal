package com.examportal.admin.category.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.examportal.admin.category.dto.CategoryRequest;
import com.examportal.admin.category.dto.CategoryResponse;

public interface CategoryService {
    CategoryResponse create(CategoryRequest request);
    CategoryResponse update(String uuid, CategoryRequest request);
    void delete(String uuid);
    CategoryResponse activate(String uuid);
    CategoryResponse deactivate(String uuid);
    CategoryResponse findByUuid(String uuid);
    Page<CategoryResponse> findAll(Pageable pageable, boolean activeOnly);
}
