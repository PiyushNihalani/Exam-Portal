package com.examportal.student.dto;

import com.examportal.domain.enums.AnswerOption;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class SubmitTestRequest {
    @NotNull
    private List<AnswerEntry> answers;

    @Data
    public static class AnswerEntry {
        @NotBlank
        private String testQuestionUuid;
        @NotNull
        private AnswerOption selectedAnswer;
    }
}
