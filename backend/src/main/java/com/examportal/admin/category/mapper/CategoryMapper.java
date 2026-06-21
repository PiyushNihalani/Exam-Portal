package com.examportal.admin.category.mapper;

import com.examportal.admin.category.dto.CategoryResponse;
import com.examportal.domain.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {
    @Mapping(target = "questionCount", expression = "java(category.getQuestions().stream().filter(q -> Boolean.TRUE.equals(q.getActive())).count())")
    CategoryResponse toResponse(Category category);
}
