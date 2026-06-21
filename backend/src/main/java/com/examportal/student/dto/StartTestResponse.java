package com.examportal.student.dto;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class StartTestResponse {
    private String studentTestUuid;
    private String testName;
    private Integer durationMinutes;
    private LocalDateTime startTime;
    private Integer remainingTimeSeconds;
    private Boolean completed;
    private List<QuestionForStudent> questions;
}
