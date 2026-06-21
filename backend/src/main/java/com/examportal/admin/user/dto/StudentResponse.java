package com.examportal.admin.user.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class StudentResponse {
    private String uuid;
    private String name;
    private String email;
    private Boolean active;
    private LocalDateTime createdAt;
}
