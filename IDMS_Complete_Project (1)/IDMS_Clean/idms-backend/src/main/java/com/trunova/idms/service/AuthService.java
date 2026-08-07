package com.trunova.idms.service;

import com.trunova.idms.dto.AuthRequest;
import com.trunova.idms.dto.AuthResponse;
import com.trunova.idms.model.User;
import com.trunova.idms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final AuditService auditService;

    // In-memory OTP store (production: use Redis)
    private final Map<String, String> otpStore = new ConcurrentHashMap<>();

    @Transactional
    public AuthResponse register(AuthRequest.Register req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        User.Role role = User.Role.EMPLOYEE;
        if (req.getRole() != null) {
            try { role = User.Role.valueOf(req.getRole().toUpperCase()); }
            catch (IllegalArgumentException ignored) {}
        }
        User user = User.builder()
            .fullName(req.getFullName())
            .email(req.getEmail())
            .password(passwordEncoder.encode(req.getPassword()))
            .role(role)
            .build();
        user = userRepository.save(user);
        auditService.log(user, "REGISTER", "USER", user.getUserId(), "New user registered", null);
        return buildAuthResponse(user);
    }

    @Transactional
    public AuthResponse login(AuthRequest.Login req) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );
        User user = userRepository.findByEmail(req.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        userRepository.updateLastLogin(user.getUserId(), LocalDateTime.now());
        auditService.log(user, "LOGIN", "USER", user.getUserId(), "User logged in", null);
        return buildAuthResponse(user);
    }

    public AuthResponse refresh(String refreshToken) {
        String email = jwtService.extractUsername(refreshToken);
        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        return buildAuthResponse(user);
    }

    private AuthResponse buildAuthResponse(User user) {
        String accessToken  = jwtService.generateToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .user(AuthResponse.UserInfo.builder()
                .userId(user.getUserId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole().name())
                .build())
            .build();
    }

    public void sendOtp(String email) {
        userRepository.findByEmail(email)
            .orElseThrow(() -> new IllegalArgumentException("Email not registered"));
        String otp = String.valueOf((int)(Math.random() * 900000) + 100000);
        otpStore.put(email, otp);
        // In production: send via EmailService
        System.out.println("OTP for " + email + ": " + otp); // dev only
    }

    @Transactional
    public void resetPassword(AuthRequest.ResetPassword req) {
        String storedOtp = otpStore.get(req.getEmail());
        if (storedOtp == null || !storedOtp.equals(req.getOtp())) {
            throw new IllegalArgumentException("Invalid or expired OTP");
        }
        User user = userRepository.findByEmail(req.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("User not found"));
        user.setPassword(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
        otpStore.remove(req.getEmail());
    }
}
