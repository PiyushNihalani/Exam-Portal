package com.examportal.admin;

import com.examportal.admin.category.dto.CategoryRequest;
import com.examportal.admin.category.dto.CategoryResponse;
import com.examportal.admin.category.mapper.CategoryMapper;
import com.examportal.admin.category.repository.CategoryRepository;
import com.examportal.admin.category.service.CategoryServiceImpl;
import com.examportal.admin.question.repository.QuestionRepository;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.exception.ResourceNotFoundException;
import com.examportal.domain.Category;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryService Tests")
class CategoryServiceTest {

    @Mock private CategoryRepository categoryRepository;
    @Mock private QuestionRepository  questionRepository;
    @Mock private CategoryMapper      categoryMapper;

    @InjectMocks private CategoryServiceImpl categoryService;

    private Category category;
    private CategoryResponse categoryResponse;

    @BeforeEach
    void setUp() {
        category = new Category();
        category.setId(1L);
        category.setUuid("cat-uuid-1");
        category.setName("Data Structures");
        category.setActive(true);

        categoryResponse = new CategoryResponse();
        categoryResponse.setUuid("cat-uuid-1");
        categoryResponse.setName("Data Structures");
        categoryResponse.setActive(true);
        categoryResponse.setQuestionCount(0);
    }

    @Test
    @DisplayName("Create with unique name → saves and returns response")
    void create_uniqueName_savesCategory() {
        when(categoryRepository.existsByNameIgnoreCase("Data Structures")).thenReturn(false);
        when(categoryRepository.save(any())).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(categoryResponse);

        CategoryRequest req = new CategoryRequest();
        req.setName("Data Structures");

        CategoryResponse result = categoryService.create(req);

        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Data Structures");
        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    @DisplayName("Create with duplicate name → throws BusinessRuleException")
    void create_duplicateName_throwsBusinessRuleException() {
        when(categoryRepository.existsByNameIgnoreCase("Data Structures")).thenReturn(true);

        CategoryRequest req = new CategoryRequest();
        req.setName("Data Structures");

        assertThatThrownBy(() -> categoryService.create(req))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already exists");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Delete with linked questions → throws BusinessRuleException")
    void delete_hasLinkedQuestions_throwsBusinessRuleException() {
        when(categoryRepository.findByUuid("cat-uuid-1"))
            .thenReturn(Optional.of(category));
        when(questionRepository.countByCategoryIdAndActiveTrue(1L)).thenReturn(3L);

        assertThatThrownBy(() -> categoryService.delete("cat-uuid-1"))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("3 linked question");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("Delete with no linked questions → soft deletes category")
    void delete_noLinkedQuestions_softDeletes() {
        when(categoryRepository.findByUuid("cat-uuid-1"))
            .thenReturn(Optional.of(category));
        when(questionRepository.countByCategoryIdAndActiveTrue(1L)).thenReturn(0L);
        when(categoryRepository.save(any())).thenReturn(category);

        categoryService.delete("cat-uuid-1");

        assertThat(category.getActive()).isFalse();
        verify(categoryRepository).save(category);
    }

    @Test
    @DisplayName("Find by non-existent UUID → throws ResourceNotFoundException")
    void findByUuid_notFound_throwsResourceNotFoundException() {
        when(categoryRepository.findByUuid("bad-uuid"))
            .thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.findByUuid("bad-uuid"))
            .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Update with same name → updates successfully")
    void update_sameName_updatesSuccessfully() {
        when(categoryRepository.findByUuid("cat-uuid-1"))
            .thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCaseAndIdNot("Data Structures", 1L)).thenReturn(false);
        when(categoryRepository.save(any())).thenReturn(category);
        when(categoryMapper.toResponse(category)).thenReturn(categoryResponse);

        CategoryRequest req = new CategoryRequest();
        req.setName("Data Structures");

        // Same name → no conflict because it's the same record
        CategoryResponse result = categoryService.update("cat-uuid-1", req);
        assertThat(result).isNotNull();
    }
}
