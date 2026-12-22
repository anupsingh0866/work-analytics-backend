//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.AchievementRarity;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//
//import java.time.LocalDateTime;
//
///**
// * Maps to: achievements table (V6 migration)
// *
// * Master catalogue of all possible achievements in the system.
// * Seeded by V7 migration — 8 default achievements.
// *
// * criteria_type + criteria_value: what the service layer checks to award.
// * Supported criteria_type values (enforced at service layer):
// *   TASKS_COMPLETED   → completed N tasks total
// *   TASKS_IN_DAY      → completed N tasks in a single day
// *   PERFORMANCE_STREAK → scored 95%+ for N consecutive months
// *   DAILY_STREAK      → active N consecutive days
// *   HELP_COUNT        → assisted N team members
// *   PROJECTS_LED      → led N projects to COMPLETED status
// *   PERFECT_TASKS     → completed N tasks with 100% quality
// *
// * xp_reward: added to users.xp via XpTransaction when unlocked.
// */
//@Entity
//@Table(name = "achievements")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Achievement {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(name = "name", nullable = false, length = 255)
//    private String name;
//
//    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
//    private String description;
//
//    @Column(name = "icon", nullable = false, length = 50)
//    private String icon;        // lucide icon name e.g. "trophy", "zap", "fire"
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "rarity", nullable = false, columnDefinition = "achievement_rarity")
//    private AchievementRarity rarity;
//
//    @Column(name = "criteria_type", nullable = false, length = 50)
//    private String criteriaType;
//
//    @Column(name = "criteria_value", nullable = false)
//    private Integer criteriaValue;
//
//    @Column(name = "xp_reward", nullable = false)
//    @Builder.Default
//    private Integer xpReward = 0;
//
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//}
package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.AchievementRarity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to: achievements table (V6 migration)
 *
 * Master catalogue of all possible achievements in the system.
 * Seeded by V7 migration — 8 default achievements.
 *
 * criteria_type + criteria_value: what the service layer checks to award.
 * Supported criteria_type values (enforced at service layer):
 *   TASKS_COMPLETED   → completed N tasks total
 *   TASKS_IN_DAY      → completed N tasks in a single day
 *   PERFORMANCE_STREAK → scored 95%+ for N consecutive months
 *   DAILY_STREAK      → active N consecutive days
 *   HELP_COUNT        → assisted N team members
 *   PROJECTS_LED      → led N projects to COMPLETED status
 *   PERFECT_TASKS     → completed N tasks with 100% quality
 *
 * xp_reward: added to users.xp via XpTransaction when unlocked.
 */
@Entity
@Table(name = "achievements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "icon", nullable = false, length = 50)
    private String icon;        // lucide icon name e.g. "trophy", "zap", "fire"

    @Enumerated(EnumType.STRING)
    @Column(name = "rarity", nullable = false)
    private AchievementRarity rarity;

    @Column(name = "criteria_type", nullable = false, length = 50)
    private String criteriaType;

    @Column(name = "criteria_value", nullable = false)
    private Integer criteriaValue;

    @Column(name = "xp_reward", nullable = false)
    private Integer xpReward = 0;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}