package com.examportal.auth.service;

import com.examportal.admin.user.UserRepository;
import com.examportal.auth.dto.LoginRequest;
import com.examportal.auth.dto.LoginResponse;
import com.examportal.auth.dto.RegisterStudentRequest;
import com.examportal.auth.security.JwtUtil;
import com.examportal.auth.security.UserPrincipal;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.response.ApiResponse;
import com.examportal.domain.AppUser;
import com.examportal.domain.enums.UserRole;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.jwt.expiration-ms}")
    private long expirationMs;

    @Override
    public LoginResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        String role = principal.getAuthorities().iterator().next()
                .getAuthority().replace("ROLE_", "");

        String token = jwtUtil.generateToken(principal.getUuid(), role,
                principal.getEmail(), principal.getName());

        return LoginResponse.builder()
                .token(token)
                .uuid(principal.getUuid())
                .name(principal.getName())
                .email(principal.getEmail())
                .role(role)
                .expiresIn(expirationMs)
                .build();
    }

    @Override
    public ApiResponse<Void> registerStudent(RegisterStudentRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessRuleException("Email already in use: " + request.getEmail());
        }
        AppUser student = AppUser.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.STUDENT)
                .build();
        userRepository.save(student);
        return ApiResponse.successMessage("Student registered successfully");
    }
}
