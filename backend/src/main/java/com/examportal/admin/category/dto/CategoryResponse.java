package com.examportal.admin.category.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CategoryResponse {
    private String uuid;
    private String name;
    private Boolean active;
    private LocalDateTime createdAt;
    private long questionCount;
}
