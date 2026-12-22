package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.profile.ProfileDtos;

public interface ProfileService {

    ProfileDtos.ProfileResponse          getProfile(Long userId);
    ProfileDtos.ProfileResponse          updateProfile(Long userId, ProfileDtos.UpdateProfileRequest req);
    void                                 updatePassword(Long userId, ProfileDtos.UpdatePasswordRequest req);
    ProfileDtos.SettingsResponse         updateSettings(Long userId, ProfileDtos.UpdateSettingsRequest req);
    ProfileDtos.AchievementsResponse     getAchievements(Long userId);
    PageResponse<ProfileDtos.ActivityResponse> getActivity(Long userId, int page, int limit);
    ProfileDtos.PerformanceHistoryResponse getPerformanceHistory(Long userId, String period);
}
