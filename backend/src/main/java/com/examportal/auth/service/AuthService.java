package com.examportal.auth.service;
import com.examportal.auth.dto.LoginRequest;
import com.examportal.auth.dto.LoginResponse;
import com.examportal.auth.dto.RegisterStudentRequest;
import com.examportal.common.response.ApiResponse;

public interface AuthService {
    LoginResponse login(LoginRequest request);
    ApiResponse<Void> registerStudent(RegisterStudentRequest request);
}
