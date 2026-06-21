package com.examportal.admin.dashboard.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardResponse {
    private long totalTests;
    private long activeTests;
    private long totalQuestions;
    private long totalStudents;
    private long totalCategories;
    private long totalAttempts;
}
