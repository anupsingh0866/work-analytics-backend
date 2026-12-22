package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.auth.AuthDtos;
import com.workanalytics.backend.dto.auth.LoginRequest;
import com.workanalytics.backend.dto.auth.RegisterRequest;

public interface AuthService {
    AuthDtos.LoginResponse      login(LoginRequest request);
    void                        register(RegisterRequest request);
    AuthDtos.RefreshTokenResponse refresh(AuthDtos.RefreshTokenRequest request);
    void                        logout(AuthDtos.LogoutRequest request);
    void                        forgotPassword(AuthDtos.ForgotPasswordRequest request);
    void                        resetPassword(AuthDtos.ResetPasswordRequest request);
}
