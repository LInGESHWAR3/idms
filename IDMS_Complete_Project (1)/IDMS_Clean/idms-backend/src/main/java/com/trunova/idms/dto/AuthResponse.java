package com.trunova.idms.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    @Builder.Default private String tokenType = "Bearer";
    private UserInfo user;

    @Data
    @Builder
    public static class UserInfo {
        private Long userId;
        private String email;
        private String fullName;
        private String role;
    }
}
