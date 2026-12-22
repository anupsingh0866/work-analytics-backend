package com.workanalytics.backend.dto.profile;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * All Profile & Settings DTOs.
 * Covers: GET /profile, PUT /profile, PUT /profile/password,
 *         PUT /profile/settings, GET /profile/achievements,
 *         GET /profile/activity, GET /profile/performance
 */
public class ProfileDtos {

    // -------------------------------------------------------------------------
    // GET /profile  —  full profile response
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ProfileResponse {
        private UserProfile user;
        private ProfileStats stats;
        private List<AchievementResponse> achievements;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserProfile {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private String avatar;
        private UserRole role;
        private String department;
        private String designation;
        private String location;
        private String bio;
        private LocalDate joiningDate;
        private Boolean canManageUsers;

        // Gamification
        private Integer level;
        private Integer xp;
        private Integer nextLevelXp;
        private BigDecimal performanceScore;

        // Settings nested in profile response
        private SettingsResponse settings;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProfileStats {
        private Long activeTasks;
        private Long completedTasks;
        private BigDecimal performanceScore;
        private Long teamMembers;           // for manager: count of their team
        private Long projectsManaged;       // for manager: active projects
        private Long projectsJoined;        // for employee: projects they're in
    }

    // -------------------------------------------------------------------------
    // PUT /profile  —  update own profile
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateProfileRequest {

        @Size(max = 255)
        private String name;

        @Size(max = 20)
        private String phone;

        @Size(max = 255)
        private String location;

        @Size(max = 1000)
        private String bio;

        private String avatar;              // base64 or URL
    }

    // -------------------------------------------------------------------------
    // PUT /profile/password
    // -------------------------------------------------------------------------

    @Data
    public static class UpdatePasswordRequest {

        @NotBlank(message = "Current password is required")
        private String currentPassword;

        @NotBlank(message = "New password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String newPassword;
    }

    // -------------------------------------------------------------------------
    // GET /profile/settings  +  nested in ProfileResponse
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SettingsResponse {
        private ThemeType theme;
        private String language;
        private String timezone;
        private Boolean emailNotifications;
        private Boolean pushNotifications;
        private Boolean taskReminders;
        private Boolean weeklyReport;
        private Boolean mentionNotifications;
        private Boolean showEmail;
        private Boolean showPhone;
        private Boolean showActivity;
        private Integer tasksPerPage;
        private DefaultViewType defaultTaskView;
        private Boolean autoAssignTasks;
        private Boolean showCompletedTasks;
    }

    // -------------------------------------------------------------------------
    // PUT /profile/settings
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateSettingsRequest {
        private ThemeType theme;
        private String language;
        private String timezone;
        private Boolean emailNotifications;
        private Boolean pushNotifications;
        private Boolean taskReminders;
        private Boolean weeklyReport;
        private Boolean mentionNotifications;
        private Boolean showEmail;
        private Boolean showPhone;
        private Boolean showActivity;

        @Min(value = 5, message = "Tasks per page must be at least 5")
        @Max(value = 100, message = "Tasks per page must not exceed 100")
        private Integer tasksPerPage;

        private DefaultViewType defaultTaskView;
        private Boolean autoAssignTasks;
        private Boolean showCompletedTasks;
    }

    // -------------------------------------------------------------------------
    // GET /profile/achievements
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AchievementsResponse {
        private Integer totalAchievements;
        private Integer unlockedCount;
        private List<AchievementResponse> achievements;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class AchievementResponse {
        private Long id;
        private String name;
        private String description;
        private String icon;
        private AchievementRarity rarity;
        private Integer criteriaValue;
        private Integer xpReward;

        // User-specific fields
        private Integer progress;           // current user's progress
        private Boolean unlocked;
        private LocalDateTime unlockedAt;
        private Integer progressPercentage; // 0–100
    }

    // -------------------------------------------------------------------------
    // GET /profile/activity?page=1&limit=20
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActivityResponse {
        private Long id;
        private String action;
        private String entityType;
        private Long entityId;
        private String entityName;          // resolved name (task title, project name)
        private String timeAgo;             // "2 hours ago"
        private LocalDateTime createdAt;
    }

    // -------------------------------------------------------------------------
    // GET /profile/performance?period=YEAR|MONTH|WEEK
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PerformanceHistoryResponse {
        private String period;              // "YEAR", "MONTH", "WEEK"
        private List<PerformancePoint> history;

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class PerformancePoint {
            private String label;           // "Jan", "Feb", "Week 1" etc.
            private LocalDate periodDate;
            private BigDecimal performanceScore;
            private Integer tasksCompleted;
            private Integer tasksTotal;
        }
    }

    // -------------------------------------------------------------------------
    // XP Transaction response (for XP history / level-up feedback)
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class XpTransactionResponse {
        private Long id;
        private Integer amount;
        private String reason;
        private String relatedType;
        private Long relatedId;
        private LocalDateTime createdAt;
    }
}
