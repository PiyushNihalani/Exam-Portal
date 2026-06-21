package com.examportal.student.dto;

import lombok.Data;

@Data
public class QuestionForStudent {
    private String uuid;            // testQuestion UUID
    private Integer questionNumber;
    private String questionText;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private Integer marks;
    private String selectedAnswer;  // null if not answered yet
}
