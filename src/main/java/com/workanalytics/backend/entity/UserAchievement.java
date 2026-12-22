package com.workanalytics.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to: user_achievements table (V6 migration)
 *
 * Tracks each user's progress toward and unlock of each achievement.
 * Unique constraint: one row per (user, achievement) pair.
 *
 * progress: current count toward achievements.criteria_value.
 * unlocked: true when progress >= criteria_value.
 * unlocked_at: timestamp when first unlocked (never reset even if progress drops).
 *
 * Flow:
 *  1. Row created with progress=0, unlocked=false when user first qualifies to track.
 *  2. Service increments progress on qualifying events.
 *  3. When progress >= criteria_value → set unlocked=true, unlocked_at=NOW().
 *  4. Fire ACHIEVEMENT_UNLOCKED notification + XpTransaction.
 */
@Entity
@Table(
    name = "user_achievements",
    uniqueConstraints = @UniqueConstraint(
        name = "uq_user_achievement",
        columnNames = {"user_id", "achievement_id"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserAchievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievement achievement;
    @Builder.Default
    @Column(name = "progress", nullable = false)
    private Integer progress = 0;
    @Builder.Default
    @Column(name = "unlocked", nullable = false)
    private Boolean unlocked = false;

    @Column(name = "unlocked_at")
    private LocalDateTime unlockedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public void unlock() {
        if (!this.unlocked) {
            this.unlocked = true;
            this.unlockedAt = LocalDateTime.now();
        }
    }

    public int getProgressPercentage(int criteriaValue) {
        if (criteriaValue <= 0) return 100;
        return Math.min(100, (this.progress * 100) / criteriaValue);
    }
}
