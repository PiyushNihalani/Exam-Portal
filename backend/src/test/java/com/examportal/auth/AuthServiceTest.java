package com.examportal.auth;

import com.examportal.admin.user.UserRepository;
import com.examportal.auth.dto.LoginRequest;
import com.examportal.auth.dto.LoginResponse;
import com.examportal.auth.dto.RegisterStudentRequest;
import com.examportal.auth.security.JwtUtil;
import com.examportal.auth.security.UserPrincipal;
import com.examportal.auth.service.AuthServiceImpl;
import com.examportal.common.exception.BusinessRuleException;
import com.examportal.common.response.ApiResponse;
import com.examportal.domain.AppUser;
import com.examportal.domain.enums.UserRole;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService Tests")
class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private JwtUtil jwtUtil;
    @Mock private UserRepository userRepository;
    @Mock private PasswordEncoder passwordEncoder;

    @InjectMocks private AuthServiceImpl authService;

    private AppUser adminUser;
    private AppUser studentUser;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(authService, "expirationMs", 28800000L);

        adminUser = AppUser.builder()
            .name("Admin User").email("admin@examportal.com")
            .password("$2a$12$hashed").role(UserRole.ADMIN).build();
        adminUser.setId(1L);
        adminUser.setUuid("admin-uuid");
        adminUser.setActive(true);

        studentUser = AppUser.builder()
            .name("Student One").email("student@example.com")
            .password("$2a$12$hashed").role(UserRole.STUDENT).build();
        studentUser.setId(2L);
        studentUser.setUuid("student-uuid");
        studentUser.setActive(true);
    }

    // ── Login tests ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Valid admin credentials → returns JWT with ADMIN role")
    void login_validAdminCredentials_returnsAdminJwt() {
        UserPrincipal principal = new UserPrincipal(adminUser);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtUtil.generateToken(anyString(), anyString(), anyString(), anyString())).thenReturn("mock-jwt-token");

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@examportal.com");
        req.setPassword("password");

        LoginResponse response = authService.login(req);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isEqualTo("mock-jwt-token");
        assertThat(response.getRole()).isEqualTo("ADMIN");
        assertThat(response.getEmail()).isEqualTo("admin@examportal.com");
        assertThat(response.getName()).isEqualTo("Admin User");
    }

    @Test
    @DisplayName("Valid student credentials → returns JWT with STUDENT role")
    void login_validStudentCredentials_returnsStudentJwt() {
        UserPrincipal principal = new UserPrincipal(studentUser);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtUtil.generateToken(anyString(), anyString(), anyString(), anyString())).thenReturn("student-token");

        LoginRequest req = new LoginRequest();
        req.setEmail("student@example.com");
        req.setPassword("password");

        LoginResponse response = authService.login(req);

        assertThat(response.getRole()).isEqualTo("STUDENT");
        assertThat(response.getToken()).isEqualTo("student-token");
    }

    @Test
    @DisplayName("Wrong password → BadCredentialsException propagated")
    void login_wrongPassword_throwsBadCredentials() {
        when(authenticationManager.authenticate(any()))
            .thenThrow(new BadCredentialsException("Bad credentials"));

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@examportal.com");
        req.setPassword("wrongpassword");

        assertThatThrownBy(() -> authService.login(req))
            .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    @DisplayName("Login response contains correct expiresIn value")
    void login_responseContainsCorrectExpiresIn() {
        UserPrincipal principal = new UserPrincipal(adminUser);
        Authentication auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());

        when(authenticationManager.authenticate(any())).thenReturn(auth);
        when(jwtUtil.generateToken(anyString(), anyString(), anyString(), anyString())).thenReturn("token");

        LoginRequest req = new LoginRequest();
        req.setEmail("admin@examportal.com");
        req.setPassword("password");

        LoginResponse response = authService.login(req);
        assertThat(response.getExpiresIn()).isEqualTo(28800000L);
    }

    // ── Register tests ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("New student email → registers successfully")
    void registerStudent_newEmail_savesStudent() {
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("$encoded$");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegisterStudentRequest req = new RegisterStudentRequest();
        req.setName("New Student");
        req.setEmail("new@example.com");
        req.setPassword("password123");

        ApiResponse<Void> response = authService.registerStudent(req);

        assertThat(response.isSuccess()).isTrue();
        assertThat(response.getMessage()).contains("successfully");
        verify(userRepository, times(1)).save(any(AppUser.class));
    }

    @Test
    @DisplayName("Duplicate email → throws BusinessRuleException")
    void registerStudent_duplicateEmail_throwsBusinessRuleException() {
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        RegisterStudentRequest req = new RegisterStudentRequest();
        req.setName("Someone");
        req.setEmail("existing@example.com");
        req.setPassword("password123");

        assertThatThrownBy(() -> authService.registerStudent(req))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("already in use");

        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Password is encoded before saving")
    void registerStudent_passwordIsEncoded() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode("plaintext")).thenReturn("$2a$encoded$");
        when(userRepository.save(any())).thenAnswer(inv -> {
            AppUser saved = inv.getArgument(0);
            assertThat(saved.getPassword()).isEqualTo("$2a$encoded$");
            assertThat(saved.getPassword()).doesNotContain("plaintext");
            return saved;
        });

        RegisterStudentRequest req = new RegisterStudentRequest();
        req.setName("Test"); req.setEmail("t@t.com"); req.setPassword("plaintext");
        authService.registerStudent(req);

        verify(passwordEncoder).encode("plaintext");
    }

    @Test
    @DisplayName("Registered user has STUDENT role")
    void registerStudent_savedUserHasStudentRole() {
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");
        when(userRepository.save(any())).thenAnswer(inv -> {
            AppUser saved = inv.getArgument(0);
            assertThat(saved.getRole()).isEqualTo(UserRole.STUDENT);
            return saved;
        });

        RegisterStudentRequest req = new RegisterStudentRequest();
        req.setName("Test"); req.setEmail("t@t.com"); req.setPassword("pass");
        authService.registerStudent(req);
    }
}
