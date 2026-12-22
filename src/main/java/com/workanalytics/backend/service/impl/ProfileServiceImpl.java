package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.profile.ProfileDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.exception.*;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.AchievementService;
import com.workanalytics.backend.service.ProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService {

    private final UserRepository               userRepository;
    private final UserSettingsRepository       userSettingsRepository;
    private final ActivityLogRepository        activityLogRepository;
    private final PerformanceHistoryRepository performanceHistoryRepository;
    private final ProjectRepository            projectRepository;
    private final TaskRepository               taskRepository;
    private final ProjectMemberRepository      projectMemberRepository;
    private final AchievementService           achievementService;
    private final PasswordEncoder              passwordEncoder;

    // ── GET /profile ──────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProfileDtos.ProfileResponse getProfile(Long userId) {
        User user = findUser(userId);
        UserSettings settings = userSettingsRepository.findByUserId(userId).orElse(null);

        // Stats
        long activeTasks    = taskRepository.countTotalByUser(userId)
                            - taskRepository.countCompletedByUser(userId);
        long completedTasks = taskRepository.countCompletedByUser(userId);

        long teamMembers     = 0;
        long projectsManaged = 0;
        long projectsJoined  = 0;

        if (user.getRole() == UserRole.MANAGER || user.getRole() == UserRole.ADMIN) {
            projectsManaged = projectRepository.findAllByManagerFiltered(
                    userId, null, null, PageRequest.of(0, 1000)).getTotalElements();
            // All unique members across managed projects
            teamMembers = userRepository.findByProjectId(userId).size();
        } else {
            projectsJoined = projectMemberRepository.findByUserId(userId).size();
        }

        // Top unlocked achievements (last 3 for profile header)
        ProfileDtos.AchievementsResponse achievementsResponse =
                achievementService.getAchievementsForUser(userId);

        List<ProfileDtos.AchievementResponse> unlockedAchievements = achievementsResponse
                .getAchievements()
                .stream()
                .filter(a -> Boolean.TRUE.equals(a.getUnlocked()))
                .limit(3)
                .toList();

        return ProfileDtos.ProfileResponse.builder()
                .user(ProfileDtos.UserProfile.builder()
                        .id(user.getId())
                        .name(user.getName())
                        .email(user.getEmail())
                        .phone(user.getPhone())
                        .avatar(user.getAvatar())
                        .role(user.getRole())
                        .department(user.getDepartment())
                        .designation(user.getDesignation())
                        .location(user.getLocation())
                        .bio(user.getBio())
                        .joiningDate(user.getJoiningDate())
                        .canManageUsers(user.getCanManageUsers())
                        .level(user.getLevel())
                        .xp(user.getXp())
                        .nextLevelXp(user.getNextLevelXp())
                        .performanceScore(user.getPerformanceScore())
                        .settings(settings != null ? toSettingsResponse(settings) : null)
                        .build())
                .stats(ProfileDtos.ProfileStats.builder()
                        .activeTasks(activeTasks)
                        .completedTasks(completedTasks)
                        .performanceScore(user.getPerformanceScore())
                        .teamMembers(teamMembers)
                        .projectsManaged(projectsManaged)
                        .projectsJoined(projectsJoined)
                        .build())
                .achievements(unlockedAchievements)
                .build();
    }

    // ── PUT /profile ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProfileDtos.ProfileResponse updateProfile(Long userId,
                                                      ProfileDtos.UpdateProfileRequest req) {
        User user = findUser(userId);

        if (req.getName()   != null) user.setName(req.getName());
        if (req.getPhone()  != null) user.setPhone(req.getPhone());
        if (req.getLocation()!= null) user.setLocation(req.getLocation());
        if (req.getBio()    != null) user.setBio(req.getBio());
        if (req.getAvatar() != null) user.setAvatar(req.getAvatar());

        userRepository.save(user);
        return getProfile(userId);
    }

    // ── PUT /profile/password ─────────────────────────────────────────────────

    @Override
    @Transactional
    public void updatePassword(Long userId, ProfileDtos.UpdatePasswordRequest req) {
        User user = findUser(userId);

        if (!passwordEncoder.matches(req.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }

        user.setPasswordHash(passwordEncoder.encode(req.getNewPassword()));
        userRepository.save(user);
    }

    // ── PUT /profile/settings ─────────────────────────────────────────────────

    @Override
    @Transactional
    public ProfileDtos.SettingsResponse updateSettings(Long userId,
                                                        ProfileDtos.UpdateSettingsRequest req) {
        UserSettings settings = userSettingsRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = findUser(userId);
                    UserSettings s = UserSettings.builder().user(user).build();
                    return userSettingsRepository.save(s);
                });

        if (req.getTheme()              != null) settings.setTheme(req.getTheme());
        if (req.getLanguage()           != null) settings.setLanguage(req.getLanguage());
        if (req.getTimezone()           != null) settings.setTimezone(req.getTimezone());
        if (req.getEmailNotifications() != null) settings.setEmailNotifications(req.getEmailNotifications());
        if (req.getPushNotifications()  != null) settings.setPushNotifications(req.getPushNotifications());
        if (req.getTaskReminders()      != null) settings.setTaskReminders(req.getTaskReminders());
        if (req.getWeeklyReport()       != null) settings.setWeeklyReport(req.getWeeklyReport());
        if (req.getMentionNotifications()!= null) settings.setMentionNotifications(req.getMentionNotifications());
        if (req.getShowEmail()          != null) settings.setShowEmail(req.getShowEmail());
        if (req.getShowPhone()          != null) settings.setShowPhone(req.getShowPhone());
        if (req.getShowActivity()       != null) settings.setShowActivity(req.getShowActivity());
        if (req.getTasksPerPage()       != null) settings.setTasksPerPage(req.getTasksPerPage());
        if (req.getDefaultTaskView()    != null) settings.setDefaultTaskView(req.getDefaultTaskView());
        if (req.getAutoAssignTasks()    != null) settings.setAutoAssignTasks(req.getAutoAssignTasks());
        if (req.getShowCompletedTasks() != null) settings.setShowCompletedTasks(req.getShowCompletedTasks());

        userSettingsRepository.save(settings);
        return toSettingsResponse(settings);
    }

    // ── GET /profile/achievements ─────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProfileDtos.AchievementsResponse getAchievements(Long userId) {
        return achievementService.getAchievementsForUser(userId);
    }

    // ── GET /profile/activity ─────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProfileDtos.ActivityResponse> getActivity(Long userId,
                                                                   int page, int limit) {
        Page<ActivityLog> result = activityLogRepository
                .findByUserIdOrderByCreatedAtDesc(userId, PageRequest.of(page - 1, limit));

        return PageResponse.of(result.map(al -> ProfileDtos.ActivityResponse.builder()
                .id(al.getId())
                .action(al.getAction())
                .entityType(al.getEntityType())
                .entityId(al.getEntityId())
                .entityName(resolveEntityName(al))
                .timeAgo(timeAgo(al.getCreatedAt()))
                .createdAt(al.getCreatedAt())
                .build()));
    }

    // ── GET /profile/performance ──────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProfileDtos.PerformanceHistoryResponse getPerformanceHistory(Long userId,
                                                                         String period) {
        String periodType = "WEEK".equalsIgnoreCase(period) ? "WEEKLY" : "MONTHLY";
        int limit = "YEAR".equalsIgnoreCase(period) ? 12 : 6;

        List<PerformanceHistory> history = performanceHistoryRepository
                .findByUserIdAndPeriodTypeOrderByDateDesc(
                        userId, periodType, PageRequest.of(0, limit));

        List<ProfileDtos.PerformanceHistoryResponse.PerformancePoint> points =
                history.stream()
                        .map(ph -> ProfileDtos.PerformanceHistoryResponse.PerformancePoint.builder()
                                .label(formatPeriodLabel(ph.getPeriodDate(), periodType))
                                .periodDate(ph.getPeriodDate())
                                .performanceScore(ph.getPerformanceScore())
                                .tasksCompleted(ph.getTasksCompleted())
                                .tasksTotal(ph.getTasksTotal())
                                .build())
                        .toList();

        return ProfileDtos.PerformanceHistoryResponse.builder()
                .period(period.toUpperCase())
                .history(points)
                .build();
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User findUser(Long userId) {
        return userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    private ProfileDtos.SettingsResponse toSettingsResponse(UserSettings s) {
        return ProfileDtos.SettingsResponse.builder()
                .theme(s.getTheme())
                .language(s.getLanguage())
                .timezone(s.getTimezone())
                .emailNotifications(s.getEmailNotifications())
                .pushNotifications(s.getPushNotifications())
                .taskReminders(s.getTaskReminders())
                .weeklyReport(s.getWeeklyReport())
                .mentionNotifications(s.getMentionNotifications())
                .showEmail(s.getShowEmail())
                .showPhone(s.getShowPhone())
                .showActivity(s.getShowActivity())
                .tasksPerPage(s.getTasksPerPage())
                .defaultTaskView(s.getDefaultTaskView())
                .autoAssignTasks(s.getAutoAssignTasks())
                .showCompletedTasks(s.getShowCompletedTasks())
                .build();
    }

    private String resolveEntityName(ActivityLog al) {
        // Best-effort entity name resolution without N+1 — details map may have the title
        if (al.getDetails() != null && al.getDetails().containsKey("title")) {
            return al.getDetails().get("title").toString();
        }
        return al.getEntityType() + " #" + al.getEntityId();
    }

    private String formatPeriodLabel(java.time.LocalDate date, String periodType) {
        if ("WEEKLY".equals(periodType)) {
            return "Week of " + date.getDayOfMonth() + " "
                    + date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        }
        return date.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH)
                + " " + date.getYear();
    }

    private String timeAgo(LocalDateTime time) {
        Duration d = Duration.between(time, LocalDateTime.now());
        if (d.toMinutes() < 1)  return "just now";
        if (d.toMinutes() < 60) return d.toMinutes() + "m ago";
        if (d.toHours()   < 24) return d.toHours()   + "h ago";
        if (d.toDays()    < 30) return d.toDays()    + "d ago";
        return ChronoUnit.MONTHS.between(time, LocalDateTime.now()) + " months ago";
    }
}
