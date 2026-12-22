package com.workanalytics.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Maps to: work_logs table (V4 migration)
 *
 * Each row = one work session logged by a user against a task.
 * project_id is denormalized here for efficient project-level hours reporting
 * without joining through tasks every time.
 *
 * After INSERT/UPDATE/DELETE → DB trigger fn_sync_task_logged_hours
 * automatically recalculates tasks.logged_hours.
 */
@Entity
@Table(name = "work_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    /**
     * Denormalized from task.project — avoids JOIN in reporting queries.
     * Must always match task.project at insertion time (enforced at service layer).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "hours", nullable = false, precision = 8, scale = 2)
    private BigDecimal hours;           // must be > 0 (DB CHECK constraint)

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "log_date", nullable = false)
    private LocalDate logDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public boolean isDeleted() {
        return this.deletedAt != null;
    }
}
