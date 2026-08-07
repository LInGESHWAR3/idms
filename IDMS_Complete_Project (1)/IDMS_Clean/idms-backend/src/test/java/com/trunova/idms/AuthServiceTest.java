package com.trunova.idms;

import com.trunova.idms.dto.AuthRequest;
import com.trunova.idms.dto.AuthResponse;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.UserRepository;
import com.trunova.idms.service.AuditService;
import com.trunova.idms.service.AuthService;
import com.trunova.idms.service.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository       userRepository;
    @Mock PasswordEncoder      passwordEncoder;
    @Mock JwtService           jwtService;
    @Mock AuthenticationManager authenticationManager;
    @Mock AuditService         auditService;

    @InjectMocks AuthService authService;

    @BeforeEach
    void setUp() {
        // Lenient stubs for JwtService
        lenient().when(jwtService.generateToken(any())).thenReturn("mock-access-token");
        lenient().when(jwtService.generateRefreshToken(any())).thenReturn("mock-refresh-token");
    }

    @Test
    void register_success() {
        AuthRequest.Register req = new AuthRequest.Register();
        req.setFullName("Test User");
        req.setEmail("test@example.com");
        req.setPassword("password123");
        req.setRole("EMPLOYEE");

        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("hashed_password");

        User savedUser = User.builder()
            .userId(1L).fullName("Test User").email("test@example.com")
            .password("hashed_password").role(User.Role.EMPLOYEE).isActive(true).build();
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        doNothing().when(auditService).log(any(), anyString(), anyString(), any(), anyString(), any());

        AuthResponse response = authService.register(req);

        assertThat(response).isNotNull();
        assertThat(response.getAccessToken()).isEqualTo("mock-access-token");
        assertThat(response.getUser().getEmail()).isEqualTo("test@example.com");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_duplicateEmail_throwsException() {
        AuthRequest.Register req = new AuthRequest.Register();
        req.setEmail("exists@example.com");
        req.setPassword("pass123");

        when(userRepository.existsByEmail("exists@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(req))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Email already registered");
    }

    @Test
    void login_success() {
        AuthRequest.Login req = new AuthRequest.Login();
        req.setEmail("test@example.com");
        req.setPassword("password123");

        User user = User.builder()
            .userId(1L).email("test@example.com").password("hashed")
            .role(User.Role.EMPLOYEE).isActive(true).build();

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        doNothing().when(auditService).log(any(), anyString(), anyString(), any(), anyString(), any());

        AuthResponse response = authService.login(req);

        assertThat(response.getAccessToken()).isEqualTo("mock-access-token");
        assertThat(response.getUser().getRole()).isEqualTo("EMPLOYEE");
    }
}
