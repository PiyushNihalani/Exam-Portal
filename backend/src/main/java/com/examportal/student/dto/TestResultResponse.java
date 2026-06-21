package com.examportal.student.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class TestResultResponse {
    private String studentTestUuid;
    private String testName;
    private Integer score;
    private Integer totalMarks;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<AnswerDetail> answers;

    @Data
    public static class AnswerDetail {
        private String questionText;
        private String selectedAnswer;
        private String correctAnswer;
        private Boolean isCorrect;
        private Integer marksAwarded;
    }
}
