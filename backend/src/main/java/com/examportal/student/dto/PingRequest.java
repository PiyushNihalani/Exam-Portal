package com.examportal.student.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PingRequest {
    @NotNull
    @Min(0)
    private Integer remainingTimeSeconds;
}
