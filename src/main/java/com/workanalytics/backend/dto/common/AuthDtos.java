package com.workanalytics.backend.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Auth response/request DTOs bundled in one file for auth package clarity.
 */
public class AuthDtos {

    // -------------------------------------------------------------------------
    // POST /auth/login  →  Response
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class LoginResponse {
        private UserInfo user;
        private TokenInfo tokens;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class UserInfo {
            private Long id;
            private String name;
            private String email;
            private UserRole role;
            private Boolean canManageUsers;
            private String avatar;
            private String department;
            private String designation;
        }

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class TokenInfo {
            private String accessToken;
            private String refreshToken;
            private Long expiresIn;      // seconds
        }
    }

    // -------------------------------------------------------------------------
    // POST /auth/refresh  →  Request + Response
    // -------------------------------------------------------------------------

    @Data
    public static class RefreshTokenRequest {
        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshTokenResponse {
        private String accessToken;
        private String refreshToken;
        private Long expiresIn;
    }

    // -------------------------------------------------------------------------
    // POST /auth/forgot-password  →  Request
    // -------------------------------------------------------------------------

    @Data
    public static class ForgotPasswordRequest {
        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;
    }

    // -------------------------------------------------------------------------
    // POST /auth/reset-password  →  Request
    // -------------------------------------------------------------------------

    @Data
    public static class ResetPasswordRequest {
        @NotBlank(message = "Token is required")
        private String token;

        @NotBlank(message = "New password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String newPassword;
    }

    // -------------------------------------------------------------------------
    // POST /auth/logout  →  Request (token to revoke)
    // -------------------------------------------------------------------------

    @Data
    public static class LogoutRequest {
        @NotBlank(message = "Refresh token is required")
        private String refreshToken;
    }
}
