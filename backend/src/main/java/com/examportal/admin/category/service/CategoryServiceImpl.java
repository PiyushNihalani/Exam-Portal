package com.examportal.admin.category.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.examportal.admin.category.dto.CategoryRequest;
import com.examportal.admin.category.dto.CategoryResponse;
import com.examportal.admin.category.mapper.CategoryMapper;
import com.examportal.admin.category.repository.CategoryRepository;
import com.examportal.admin.question.repository.QuestionRepository;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.exception.ResourceNotFoundException;
import com.examportal.domain.Category;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final QuestionRepository  questionRepository;
    private final CategoryMapper      categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new BusinessRuleException("Category already exists: " + request.getName());
        }
        Category category = Category.builder().name(request.getName()).build();
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(String uuid, CategoryRequest request) {
        Category category = findByUuidOrThrow(uuid);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), category.getId())) {
            throw new BusinessRuleException("Category name already in use: " + request.getName());
        }
        category.setName(request.getName());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public void delete(String uuid) {
        Category category = findByUuidOrThrow(uuid);
        long linkedQuestions = questionRepository.countByCategoryIdAndActiveTrue(category.getId());
        if (linkedQuestions > 0) {
            throw new BusinessRuleException(
                    "Cannot delete category with " + linkedQuestions + " linked question(s). " +
                    "Remove or reassign questions first.");
        }
        category.setActive(Boolean.FALSE);
        categoryRepository.save(category);
    }

    @Override
    @Transactional
    public CategoryResponse activate(String uuid) {
        Category category = findByUuidOrThrow(uuid);
        category.setActive(Boolean.TRUE);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse deactivate(String uuid) {
        Category category = findByUuidOrThrow(uuid);
        category.setActive(Boolean.FALSE);
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse findByUuid(String uuid) {
        return categoryMapper.toResponse(findByUuidOrThrow(uuid));
    }

    @Override
    public Page<CategoryResponse> findAll(Pageable pageable, boolean activeOnly) {
        Page<Category> categories = activeOnly
                ? categoryRepository.findByActiveTrue(pageable)
                : categoryRepository.findAll(pageable);
        return categories.map(categoryMapper::toResponse);
    }

    private Category findByUuidOrThrow(String uuid) {
        return categoryRepository.findByUuid(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("Category", uuid));
    }
}
