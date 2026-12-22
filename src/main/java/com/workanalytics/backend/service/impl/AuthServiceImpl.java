package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.auth.AuthDtos;
import com.workanalytics.backend.dto.auth.LoginRequest;
import com.workanalytics.backend.dto.auth.RegisterRequest;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;
import com.workanalytics.backend.exception.*;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.security.JwtUtil;
import com.workanalytics.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository         userRepository;
    private final PendingUserRepository  pendingUserRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final PasswordEncoder        passwordEncoder;
    private final JwtUtil                jwtUtil;

    @Value("${app.jwt.refresh-expiration-days:30}")
    private int refreshExpirationDays;

    // ── Login ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthDtos.LoginResponse login(LoginRequest request) {
        // 1. Find user
        User user = userRepository.findByEmailAndDeletedAtIsNull(request.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        // 2. Check password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email or password");
        }

        // 3. Check account state
        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is inactive. Contact your administrator.");
        }
        if (user.getStatus() == UserStatus.SUSPENDED) {
            throw new UnauthorizedException("Account is suspended. Contact your administrator.");
        }

        // 4. Update last active
        userRepository.updateLastActive(user.getId(), LocalDateTime.now());

        // 5. Generate tokens
        String accessToken  = jwtUtil.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name());
        String refreshToken = generateAndStoreRefreshToken(user);

        return AuthDtos.LoginResponse.builder()
                .user(AuthDtos.LoginResponse.UserInfo.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .role(user.getRole())
                        .canManageUsers(user.getCanManageUsers())
                        .avatar(user.getAvatar())
                        .department(user.getDepartment())
                        .designation(user.getDesignation())
                        .build())
                .tokens(AuthDtos.LoginResponse.TokenInfo.builder()
                        .accessToken(accessToken)
                        .refreshToken(refreshToken)
                        .expiresIn(jwtUtil.getExpirationMs() / 1000)
                        .build())
                .build();
    }

    // ── Register ──────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void register(RegisterRequest request) {
        // Block if email already exists anywhere
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already in use");
        }
        if (pendingUserRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("A registration request for this email is already pending");
        }

        PendingUser pending = PendingUser.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .requestedRole(request.getRequestedRole() != null
                        ? request.getRequestedRole() : UserRole.EMPLOYEE)
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .requestDate(LocalDateTime.now())
                .build();

        pendingUserRepository.save(pending);
        log.info("New registration request from {}", request.getEmail());
    }

    // ── Refresh ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public AuthDtos.RefreshTokenResponse refresh(AuthDtos.RefreshTokenRequest request) {
        RefreshToken stored = refreshTokenRepository.findByToken(request.getRefreshToken())
                .orElseThrow(() -> new UnauthorizedException("Invalid refresh token"));

        if (!stored.isValid()) {
            throw new UnauthorizedException("Refresh token expired or revoked");
        }

        User user = stored.getUser();

        if (!user.getIsActive()) {
            throw new UnauthorizedException("Account is inactive");
        }

        // Rotate: revoke old, issue new
        refreshTokenRepository.revokeByToken(stored.getToken());
        String newRefreshToken = generateAndStoreRefreshToken(user);
        String newAccessToken  = jwtUtil.generateAccessToken(
                user.getId(), user.getEmail(), user.getRole().name());

        return AuthDtos.RefreshTokenResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .expiresIn(jwtUtil.getExpirationMs() / 1000)
                .build();
    }

    // ── Logout ────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void logout(AuthDtos.LogoutRequest request) {
        refreshTokenRepository.revokeByToken(request.getRefreshToken());
    }

    // ── Forgot password ───────────────────────────────────────────────────────

    @Override
    @Transactional
    public void forgotPassword(AuthDtos.ForgotPasswordRequest request) {
        // Always respond with success to prevent email enumeration
        userRepository.findByEmailAndDeletedAtIsNull(request.getEmail()).ifPresent(user -> {
            String token  = UUID.randomUUID().toString();
            LocalDateTime expiry = LocalDateTime.now().plusHours(2);
            userRepository.setResetToken(user.getId(), token, expiry);

            // TODO: integrate email service and send:
            // emailService.sendPasswordReset(user.getEmail(), token);
            log.info("Password reset token generated for {} (token: {})", user.getEmail(), token);
        });
    }

    // ── Reset password ────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void resetPassword(AuthDtos.ResetPasswordRequest request) {
        User user = userRepository.findByResetTokenAndDeletedAtIsNull(request.getToken())
                .orElseThrow(() -> new BadRequestException("Invalid or expired reset token"));

        if (user.getResetTokenExpiry() == null ||
            LocalDateTime.now().isAfter(user.getResetTokenExpiry())) {
            throw new BadRequestException("Reset token has expired. Please request a new one.");
        }

        String newHash = passwordEncoder.encode(request.getNewPassword());
        userRepository.updatePassword(user.getId(), newHash);

        // Revoke all refresh tokens for security
        refreshTokenRepository.revokeAllByUserId(user.getId());
        log.info("Password reset successful for user {}", user.getId());
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String generateAndStoreRefreshToken(User user) {
        String token = UUID.randomUUID().toString();
        RefreshToken rt = RefreshToken.builder()
                .user(user)
                .token(token)
                .expiresAt(LocalDateTime.now().plusDays(refreshExpirationDays))
                .isRevoked(false)
                .build();
        refreshTokenRepository.save(rt);
        return token;
    }
}
