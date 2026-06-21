package com.examportal.admin.test.dto;

import com.examportal.domain.enums.AnswerOption;
import lombok.Data;

@Data
public class TestQuestionResponse {
    private String uuid;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private AnswerOption correctAnswer;
    private Integer marks;
}
