package com.workanalytics.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to: xp_transactions table (V6 migration)
 *
 * Immutable XP ledger — never update or delete rows.
 * users.xp is a denormalized cache; this table is the source of truth.
 *
 * amount: positive = earned, negative = deducted (edge cases only)
 *
 * reason examples:
 *   TASK_COMPLETED       → +10 XP per task
 *   ACHIEVEMENT_UNLOCKED → +xpReward from achievements table
 *   STREAK_BONUS         → +25 XP for maintaining streak
 *   LEVEL_UP_BONUS       → +50 XP on level up
 *
 * related_type / related_id: links back to the entity that triggered the XP.
 */
@Entity
@Table(name = "xp_transactions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class XpTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "amount", nullable = false)
    private Integer amount;

    @Column(name = "reason", nullable = false, length = 100)
    private String reason;

    @Column(name = "related_type", length = 50)
    private String relatedType;     // "TASK" | "ACHIEVEMENT" | "STREAK" | etc.

    @Column(name = "related_id")
    private Long relatedId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
