package com.trunova.idms.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

public class AuthRequest {

    @Data
    public static class Register {
        @NotBlank private String fullName;
        @Email @NotBlank private String email;
        @NotBlank @Size(min = 6) private String password;
        private String role;
    }

    @Data
    public static class Login {
        @Email @NotBlank private String email;
        @NotBlank private String password;
    }

    @Data
    public static class ForgotPassword {
        @Email @NotBlank private String email;
    }

    @Data
    public static class ResetPassword {
        @Email @NotBlank private String email;
        @NotBlank private String otp;
        @NotBlank @Size(min = 6) private String newPassword;
    }

    @Data
    public static class Refresh {
        @NotBlank private String refreshToken;
    }
}
