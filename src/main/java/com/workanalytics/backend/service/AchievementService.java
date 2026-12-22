package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.profile.ProfileDtos;

import java.util.List;

public interface AchievementService {

    // ── Called by other services after qualifying events ─────────────────────

    /** Award XP and fire achievement evaluation after a task is completed. */
    void onTaskCompleted(Long userId, Long taskId);

    /** Evaluate TASKS_IN_DAY achievements. */
    void onDailyTaskCompleted(Long userId);

    /** Evaluate PERFORMANCE_STREAK achievements (called by scheduler). */
    void onPerformanceChecked(Long userId);

    /** Evaluate DAILY_STREAK achievements (called by scheduler). */
    void onDailyLogin(Long userId);

    /** Evaluate PROJECTS_LED (called after a project reaches COMPLETED). */
    void onProjectCompleted(Long managerId, Long projectId);

    /** General-purpose XP award — inserts XpTransaction + updates users.xp */
    void awardXp(Long userId, int amount, String reason,
                 String relatedType, Long relatedId);

    // ── API ──────────────────────────────────────────────────────────────────
    ProfileDtos.AchievementsResponse getAchievementsForUser(Long userId);
}
