package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.UserAchievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserAchievementRepository extends JpaRepository<UserAchievement, Long> {

    // All achievements for a user — profile achievements tab
    List<UserAchievement> findByUserIdOrderByUnlockedDescCreatedAtDesc(Long userId);

    // Specific achievement progress for a user
    Optional<UserAchievement> findByUserIdAndAchievementId(Long userId, Long achievementId);

    boolean existsByUserIdAndAchievementId(Long userId, Long achievementId);

    // Count unlocked achievements — for profile progress bar
    long countByUserIdAndUnlockedTrue(Long userId);

    // Count total tracked achievements for a user
    long countByUserId(Long userId);

    // All unlocked achievements for a user — for profile overview display
    List<UserAchievement> findByUserIdAndUnlockedTrueOrderByUnlockedAtDesc(Long userId);

    // -------------------------------------------------------------------------
    // Achievement evaluation — increment progress toward a criteria type
    // Called by AchievementService after qualifying events
    // -------------------------------------------------------------------------

    @Modifying
    @Query("""
        UPDATE UserAchievement ua
        SET ua.progress = ua.progress + :increment
        WHERE ua.user.id = :userId
          AND ua.achievement.criteriaType = :criteriaType
          AND ua.unlocked = false
    """)
    void incrementProgressByCriteriaType(
        @Param("userId")        Long   userId,
        @Param("criteriaType")  String criteriaType,
        @Param("increment")     int    increment
    );

    // Fetch all in-progress (not yet unlocked) achievements for evaluation
    @Query("""
        SELECT ua FROM UserAchievement ua
        JOIN FETCH ua.achievement a
        WHERE ua.user.id = :userId
          AND ua.unlocked = false
          AND a.criteriaType = :criteriaType
    """)
    List<UserAchievement> findInProgressByCriteriaType(
        @Param("userId")       Long   userId,
        @Param("criteriaType") String criteriaType
    );
}
