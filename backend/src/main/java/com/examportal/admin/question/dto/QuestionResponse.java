package com.examportal.admin.question.dto;

import com.examportal.domain.enums.AnswerOption;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class QuestionResponse {
    private String uuid;
    private String categoryUuid;
    private String categoryName;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private AnswerOption correctAnswer;
    private Boolean active;
    private LocalDateTime createdAt;
}
