package com.examportal.admin.test.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class TestResponse {
    private String uuid;
    private String name;
    private Integer durationMinutes;
    private Integer totalMarks;
    private Boolean active;
    private int questionCount;
    private LocalDateTime createdAt;
}
