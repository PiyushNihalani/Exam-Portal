package com.examportal.student.dto;

import lombok.Data;

@Data
public class ActiveTestResponse {
    private String uuid;
    private String studentTestUuid;
    private String name;
    private Integer durationMinutes;
    private Integer totalMarks;
    private String status;          // NOT_STARTED | IN_PROGRESS | COMPLETED
    private Integer score;
    private Integer questionCount;
}
