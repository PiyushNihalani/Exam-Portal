package com.examportal.admin.test.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class StudentResultResponse {
    private String studentName;
    private String studentEmail;
    private Integer score;
    private Integer totalMarks;
    private Boolean completed;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
}
