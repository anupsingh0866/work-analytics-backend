//package com.workanalytics.backend.service.impl;
//
//import com.workanalytics.backend.dto.profile.ProfileDtos;
//import com.workanalytics.backend.entity.*;
//import com.workanalytics.backend.enums.AchievementRarity;
//import com.workanalytics.backend.enums.NotificationType;
//import com.workanalytics.backend.repository.*;
//import com.workanalytics.backend.service.AchievementService;
//import com.workanalytics.backend.service.NotificationService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Map;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class AchievementServiceImpl implements AchievementService {
//
//    private final UserRepository            userRepository;
//    private final AchievementRepository     achievementRepository;
//    private final UserAchievementRepository userAchievementRepository;
//    private final XpTransactionRepository   xpTransactionRepository;
//    private final TaskRepository            taskRepository;
//    private final NotificationService       notificationService;
//
//    // XP awarded per task completion
//    private static final int XP_PER_TASK = 10;
//
//    // Level thresholds — XP needed to reach each level
//    private static final int[] LEVEL_XP = {
//            0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200, 4000
//    };
//
//    // ── Event hooks ──────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public void onTaskCompleted(Long userId, Long taskId) {
//        // 1. Award XP for completing the task
//        awardXp(userId, XP_PER_TASK, "TASK_COMPLETED", "TASK", taskId);
//
//        // 2. Evaluate TASKS_COMPLETED achievements
//        evaluateCriteriaType(userId, "TASKS_COMPLETED",
//                taskRepository.countCompletedByUser(userId).intValue());
//
//        // 3. Evaluate TASKS_IN_DAY achievements
//        onDailyTaskCompleted(userId);
//    }
//
//    @Override
//    @Transactional
//    public void onDailyTaskCompleted(Long userId) {
//        long todayCount = taskRepository.countTasksCompletedTodayByUser(userId);
//        evaluateCriteriaType(userId, "TASKS_IN_DAY", (int) todayCount);
//    }
//
//    @Override
//    @Transactional
//    public void onPerformanceChecked(Long userId) {
//        // Called by scheduler — implementation evaluates PERFORMANCE_STREAK
//        // Actual streak tracking would need a dedicated streak table (Phase 2)
//        // For now we update progress to trigger checks
//        evaluateCriteriaType(userId, "PERFORMANCE_STREAK", 0);
//    }
//
//    @Override
//    @Transactional
//    public void onDailyLogin(Long userId) {
//        evaluateCriteriaType(userId, "DAILY_STREAK", 0);
//    }
//
//    @Override
//    @Transactional
//    public void onProjectCompleted(Long managerId, Long projectId) {
//        evaluateCriteriaType(managerId, "PROJECTS_LED", 0);
//    }
//
//    // ── Core XP flow ─────────────────────────────────────────────────────────
//
//    @Override
//    @Transactional
//    public void awardXp(Long userId, int amount, String reason,
//                        String relatedType, Long relatedId) {
//        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
//        if (user == null) return;
//
//        // Insert immutable XP ledger entry
//        XpTransaction tx = XpTransaction.builder()
//                .user(user)
//                .amount(amount)
//                .reason(reason)
//                .relatedType(relatedType)
//                .relatedId(relatedId)
//                .build();
//        xpTransactionRepository.save(tx);
//
//        // Update user XP cache and check level-up
//        int newXp    = user.getXp() + amount;
//        int newLevel = calculateLevel(newXp);
//        int nextLevelXp = nextLevelThreshold(newLevel);
//
//        user.setXp(newXp);
//        user.setLevel(newLevel);
//        user.setNextLevelXp(nextLevelXp);
//        userRepository.save(user);
//
//        log.debug("User {} awarded {}XP (reason: {}). New total: {}XP level {}",
//                userId, amount, reason, newXp, newLevel);
//    }
//
//    // ── Achievement evaluation ────────────────────────────────────────────────
//
//    /**
//     * Evaluates all achievements of a given criteria_type for a user.
//     * Creates UserAchievement rows if they don't exist yet, increments progress,
//     * and unlocks when threshold is met.
//     *
//     * @param currentValue the caller's current absolute count
//     *                     (used for TASKS_COMPLETED-style absolute checks).
//     *                     Pass 0 if the achievement tracks incremental events.
//     */
//    private void evaluateCriteriaType(Long userId, String criteriaType, int currentValue) {
//        List<Achievement> achievements = achievementRepository.findByCriteriaType(criteriaType);
//
//        for (Achievement achievement : achievements) {
//
//            // Get or create the UserAchievement row
//            UserAchievement ua = userAchievementRepository
//                    .findByUserIdAndAchievementId(userId, achievement.getId())
//                    .orElseGet(() -> createUserAchievement(userId, achievement));
//
//            if (ua.getUnlocked()) continue;  // already unlocked — skip
//
//            // Update progress to the current absolute count (or increment by 1)
//            int newProgress = (currentValue > 0)
//                    ? Math.max(ua.getProgress(), currentValue)
//                    : ua.getProgress() + 1;
//
//            ua.setProgress(newProgress);
//
//            // Check if threshold met
//            if (newProgress >= achievement.getCriteriaValue()) {
//                ua.unlock();
//                userAchievementRepository.save(ua);
//
//                // Award XP reward for unlocking
//                if (achievement.getXpReward() > 0) {
//                    awardXp(userId, achievement.getXpReward(),
//                            "ACHIEVEMENT_UNLOCKED", "ACHIEVEMENT", achievement.getId());
//                }
//
//                // Send notification
//                notificationService.send(
//                        userId,
//                        NotificationType.ACHIEVEMENT_UNLOCKED,
//                        "Achievement Unlocked!",
//                        "You unlocked: " + achievement.getName(),
//                        Map.of("achievementId", achievement.getId(),
//                                "xpAwarded",     achievement.getXpReward())
//                );
//
//                log.info("User {} unlocked achievement '{}' (+{}XP)",
//                        userId, achievement.getName(), achievement.getXpReward());
//            } else {
//                userAchievementRepository.save(ua);
//            }
//        }
//    }
//
//    private UserAchievement createUserAchievement(Long userId, Achievement achievement) {
//        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow();
//        UserAchievement ua = UserAchievement.builder()
//                .user(user)
//                .achievement(achievement)
//                .progress(0)
//                .unlocked(false)
//                .build();
//        return userAchievementRepository.save(ua);
//    }
//
//    // ── Profile achievements response ─────────────────────────────────────────
//
//    @Override
//    @Transactional(readOnly = true)
//    public ProfileDtos.AchievementsResponse getAchievementsForUser(Long userId) {
//        List<Achievement> all = achievementRepository.findAllByOrderByRarityDescNameAsc();
//        List<UserAchievement> userProgress = userAchievementRepository
//                .findByUserIdOrderByUnlockedDescCreatedAtDesc(userId);
//
//        // Map achievement id → user progress
//        Map<Long, UserAchievement> progressMap = new java.util.HashMap<>();
//        for (UserAchievement ua : userProgress) {
//            progressMap.put(ua.getAchievement().getId(), ua);
//        }
//
//        List<ProfileDtos.AchievementResponse> items = all.stream()
//                .map(a -> {
//                    UserAchievement ua = progressMap.get(a.getId());
//                    int  progress    = ua != null ? ua.getProgress() : 0;
//                    boolean unlocked = ua != null && ua.getUnlocked();
//                    int pct = a.getCriteriaValue() > 0
//                            ? Math.min(100, (progress * 100) / a.getCriteriaValue())
//                            : (unlocked ? 100 : 0);
//
//                    return ProfileDtos.AchievementResponse.builder()
//                            .id(a.getId())
//                            .name(a.getName())
//                            .description(a.getDescription())
//                            .icon(a.getIcon())
//                            .rarity(a.getRarity())
//                            .criteriaValue(a.getCriteriaValue())
//                            .xpReward(a.getXpReward())
//                            .progress(progress)
//                            .unlocked(unlocked)
//                            .unlockedAt(ua != null ? ua.getUnlockedAt() : null)
//                            .progressPercentage(pct)
//                            .build();
//                }).toList();
//
//        long unlockedCount = items.stream().filter(ProfileDtos.AchievementResponse::getUnlocked).count();
//
//        return ProfileDtos.AchievementsResponse.builder()
//                .totalAchievements(all.size())
//                .unlockedCount((int) unlockedCount)
//                .achievements(items)
//                .build();
//    }
//
//    // ── Level helpers ─────────────────────────────────────────────────────────
//
//    private int calculateLevel(int xp) {
//        int level = 1;
//        for (int i = LEVEL_XP.length - 1; i >= 0; i--) {
//            if (xp >= LEVEL_XP[i]) { level = i + 1; break; }
//        }
//        return level;
//    }
//
//    private int nextLevelThreshold(int currentLevel) {
//        int idx = currentLevel; // LEVEL_XP[idx] = XP needed for currentLevel+1
//        return idx < LEVEL_XP.length ? LEVEL_XP[idx] : LEVEL_XP[LEVEL_XP.length - 1] + 1000;
//    }
//}

package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.profile.ProfileDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.AchievementRarity;
import com.workanalytics.backend.enums.NotificationType;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.AchievementService;
import com.workanalytics.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private final UserRepository            userRepository;
    private final AchievementRepository     achievementRepository;
    private final UserAchievementRepository userAchievementRepository;
    private final XpTransactionRepository   xpTransactionRepository;
    private final TaskRepository            taskRepository;
    private final NotificationService       notificationService;

    // XP awarded per task completion
    private static final int XP_PER_TASK = 10;

    // Level thresholds — XP needed to reach each level
    private static final int[] LEVEL_XP = {
            0, 100, 250, 450, 700, 1000, 1400, 1900, 2500, 3200, 4000
    };

    // ── Event hooks ──────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void onTaskCompleted(Long userId, Long taskId) {
        // 1. Award XP for completing the task
        awardXp(userId, XP_PER_TASK, "TASK_COMPLETED", "TASK", taskId);

        // 2. Evaluate TASKS_COMPLETED achievements
        evaluateCriteriaType(userId, "TASKS_COMPLETED",
                taskRepository.countCompletedByUser(userId).intValue());

        // 3. Evaluate TASKS_IN_DAY achievements
        onDailyTaskCompleted(userId);
    }

    @Override
    @Transactional
    public void onDailyTaskCompleted(Long userId) {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay   = startOfDay.plusDays(1);
        long todayCount = taskRepository.countTasksCompletedTodayByUser(
                userId, startOfDay, endOfDay);
        evaluateCriteriaType(userId, "TASKS_IN_DAY", (int) todayCount);
    }

    @Override
    @Transactional
    public void onPerformanceChecked(Long userId) {
        // Called by scheduler — implementation evaluates PERFORMANCE_STREAK
        // Actual streak tracking would need a dedicated streak table (Phase 2)
        // For now we update progress to trigger checks
        evaluateCriteriaType(userId, "PERFORMANCE_STREAK", 0);
    }

    @Override
    @Transactional
    public void onDailyLogin(Long userId) {
        evaluateCriteriaType(userId, "DAILY_STREAK", 0);
    }

    @Override
    @Transactional
    public void onProjectCompleted(Long managerId, Long projectId) {
        evaluateCriteriaType(managerId, "PROJECTS_LED", 0);
    }

    // ── Core XP flow ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void awardXp(Long userId, int amount, String reason,
                        String relatedType, Long relatedId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
        if (user == null) return;

        // Insert immutable XP ledger entry
        XpTransaction tx = XpTransaction.builder()
                .user(user)
                .amount(amount)
                .reason(reason)
                .relatedType(relatedType)
                .relatedId(relatedId)
                .build();
        xpTransactionRepository.save(tx);

        // Update user XP cache and check level-up
        int newXp    = user.getXp() + amount;
        int newLevel = calculateLevel(newXp);
        int nextLevelXp = nextLevelThreshold(newLevel);

        user.setXp(newXp);
        user.setLevel(newLevel);
        user.setNextLevelXp(nextLevelXp);
        userRepository.save(user);

        log.debug("User {} awarded {}XP (reason: {}). New total: {}XP level {}",
                userId, amount, reason, newXp, newLevel);
    }

    // ── Achievement evaluation ────────────────────────────────────────────────

    /**
     * Evaluates all achievements of a given criteria_type for a user.
     * Creates UserAchievement rows if they don't exist yet, increments progress,
     * and unlocks when threshold is met.
     *
     * @param currentValue the caller's current absolute count
     *                     (used for TASKS_COMPLETED-style absolute checks).
     *                     Pass 0 if the achievement tracks incremental events.
     */
    private void evaluateCriteriaType(Long userId, String criteriaType, int currentValue) {
        List<Achievement> achievements = achievementRepository.findByCriteriaType(criteriaType);

        for (Achievement achievement : achievements) {

            // Get or create the UserAchievement row
            UserAchievement ua = userAchievementRepository
                    .findByUserIdAndAchievementId(userId, achievement.getId())
                    .orElseGet(() -> createUserAchievement(userId, achievement));

            if (ua.getUnlocked()) continue;  // already unlocked — skip

            // Update progress to the current absolute count (or increment by 1)
            int newProgress = (currentValue > 0)
                    ? Math.max(ua.getProgress(), currentValue)
                    : ua.getProgress() + 1;

            ua.setProgress(newProgress);

            // Check if threshold met
            if (newProgress >= achievement.getCriteriaValue()) {
                ua.unlock();
                userAchievementRepository.save(ua);

                // Award XP reward for unlocking
                if (achievement.getXpReward() > 0) {
                    awardXp(userId, achievement.getXpReward(),
                            "ACHIEVEMENT_UNLOCKED", "ACHIEVEMENT", achievement.getId());
                }

                // Send notification
                notificationService.send(
                        userId,
                        NotificationType.ACHIEVEMENT_UNLOCKED,
                        "Achievement Unlocked!",
                        "You unlocked: " + achievement.getName(),
                        Map.of("achievementId", achievement.getId(),
                                "xpAwarded",     achievement.getXpReward())
                );

                log.info("User {} unlocked achievement '{}' (+{}XP)",
                        userId, achievement.getName(), achievement.getXpReward());
            } else {
                userAchievementRepository.save(ua);
            }
        }
    }

    private UserAchievement createUserAchievement(Long userId, Achievement achievement) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow();
        UserAchievement ua = UserAchievement.builder()
                .user(user)
                .achievement(achievement)
                .progress(0)
                .unlocked(false)
                .build();
        return userAchievementRepository.save(ua);
    }

    // ── Profile achievements response ─────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProfileDtos.AchievementsResponse getAchievementsForUser(Long userId) {
        List<Achievement> all = achievementRepository.findAllByOrderByRarityDescNameAsc();
        List<UserAchievement> userProgress = userAchievementRepository
                .findByUserIdOrderByUnlockedDescCreatedAtDesc(userId);

        // Map achievement id → user progress
        Map<Long, UserAchievement> progressMap = new java.util.HashMap<>();
        for (UserAchievement ua : userProgress) {
            progressMap.put(ua.getAchievement().getId(), ua);
        }

        List<ProfileDtos.AchievementResponse> items = all.stream()
                .map(a -> {
                    UserAchievement ua = progressMap.get(a.getId());
                    int  progress    = ua != null ? ua.getProgress() : 0;
                    boolean unlocked = ua != null && ua.getUnlocked();
                    int pct = a.getCriteriaValue() > 0
                            ? Math.min(100, (progress * 100) / a.getCriteriaValue())
                            : (unlocked ? 100 : 0);

                    return ProfileDtos.AchievementResponse.builder()
                            .id(a.getId())
                            .name(a.getName())
                            .description(a.getDescription())
                            .icon(a.getIcon())
                            .rarity(a.getRarity())
                            .criteriaValue(a.getCriteriaValue())
                            .xpReward(a.getXpReward())
                            .progress(progress)
                            .unlocked(unlocked)
                            .unlockedAt(ua != null ? ua.getUnlockedAt() : null)
                            .progressPercentage(pct)
                            .build();
                }).toList();

        long unlockedCount = items.stream().filter(ProfileDtos.AchievementResponse::getUnlocked).count();

        return ProfileDtos.AchievementsResponse.builder()
                .totalAchievements(all.size())
                .unlockedCount((int) unlockedCount)
                .achievements(items)
                .build();
    }

    // ── Level helpers ─────────────────────────────────────────────────────────

    private int calculateLevel(int xp) {
        int level = 1;
        for (int i = LEVEL_XP.length - 1; i >= 0; i--) {
            if (xp >= LEVEL_XP[i]) { level = i + 1; break; }
        }
        return level;
    }

    private int nextLevelThreshold(int currentLevel) {
        int idx = currentLevel; // LEVEL_XP[idx] = XP needed for currentLevel+1
        return idx < LEVEL_XP.length ? LEVEL_XP[idx] : LEVEL_XP[LEVEL_XP.length - 1] + 1000;
    }
}