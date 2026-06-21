package com.examportal.admin.question.mapper;

import com.examportal.admin.question.dto.QuestionResponse;
import com.examportal.domain.Question;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface QuestionMapper {
    @Mapping(target = "categoryUuid", source = "category.uuid")
    @Mapping(target = "categoryName", source = "category.name")
    QuestionResponse toResponse(Question question);
}
