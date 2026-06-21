package com.examportal.auth.dto;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class LoginResponse {
    private String token;
    private String uuid;
    private String name;
    private String email;
    private String role;
    private long expiresIn;
}
