package com.examportal.admin.test.mapper;

import com.examportal.admin.test.dto.TestQuestionResponse;
import com.examportal.admin.test.dto.TestResponse;
import com.examportal.domain.Test;
import com.examportal.domain.TestQuestion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TestMapper {
    @Mapping(target = "questionCount",
             expression = "java(test.getTestQuestions().stream().filter(tq -> Boolean.TRUE.equals(tq.getActive())).toList().size())")
    TestResponse toResponse(Test test);

    TestQuestionResponse toQuestionResponse(TestQuestion tq);
}
