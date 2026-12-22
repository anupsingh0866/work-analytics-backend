package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.profile.ProfileDtos;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.ProfileService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * GET  /api/v1/profile                    — full profile of current user
 * PUT  /api/v1/profile                    — update own profile
 * PUT  /api/v1/profile/password           — change own password
 * PUT  /api/v1/profile/settings           — update preferences/settings
 * GET  /api/v1/profile/achievements       — own achievements + progress
 * GET  /api/v1/profile/activity           — own activity history (paginated)
 * GET  /api/v1/profile/performance        — own performance history chart data
 */
@RestController
@RequestMapping("/api/v1/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;
    private final SecurityUtil   securityUtil;

    // GET /api/v1/profile
    @GetMapping
    public ResponseEntity<ApiResponse<ProfileDtos.ProfileResponse>> getProfile(
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(profileService.getProfile(callerId)));
    }

    // PUT /api/v1/profile
    @PutMapping
    public ResponseEntity<ApiResponse<ProfileDtos.ProfileResponse>> updateProfile(
            @Valid @RequestBody ProfileDtos.UpdateProfileRequest req,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(profileService.updateProfile(callerId, req)));
    }

    // PUT /api/v1/profile/password
    @PutMapping("/password")
    public ResponseEntity<ApiResponse<String>> updatePassword(
            @Valid @RequestBody ProfileDtos.UpdatePasswordRequest req,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        profileService.updatePassword(callerId, req);
        return ResponseEntity.ok(ApiResponse.ok("Password updated successfully"));
    }

    // PUT /api/v1/profile/settings
    @PutMapping("/settings")
    public ResponseEntity<ApiResponse<ProfileDtos.SettingsResponse>> updateSettings(
            @Valid @RequestBody ProfileDtos.UpdateSettingsRequest req,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(profileService.updateSettings(callerId, req)));
    }

    // GET /api/v1/profile/achievements
    @GetMapping("/achievements")
    public ResponseEntity<ApiResponse<ProfileDtos.AchievementsResponse>> getAchievements(
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(profileService.getAchievements(callerId)));
    }

    // GET /api/v1/profile/activity?page=1&limit=20
    @GetMapping("/activity")
    public ResponseEntity<ApiResponse<PageResponse<ProfileDtos.ActivityResponse>>> getActivity(
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "20") int limit,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                profileService.getActivity(callerId, page, limit)));
    }

    // GET /api/v1/profile/performance?period=YEAR
    @GetMapping("/performance")
    public ResponseEntity<ApiResponse<ProfileDtos.PerformanceHistoryResponse>> getPerformanceHistory(
            @RequestParam(defaultValue = "YEAR") String period,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                profileService.getPerformanceHistory(callerId, period)));
    }
}
