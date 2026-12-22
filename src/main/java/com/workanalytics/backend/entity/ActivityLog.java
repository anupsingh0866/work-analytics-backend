package com.workanalytics.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Maps to: activity_logs table (V5 migration)
 *
 * Immutable audit trail — never update, only insert.
 *
 * action examples   : TASK_CREATED, TASK_STATUS_CHANGED, COMMENT_ADDED,
 *                     USER_APPROVED, PROJECT_CREATED, ATTACHMENT_UPLOADED
 * entity_type values: TASK, PROJECT, USER, COMMENT, ATTACHMENT, WORK_LOG
 *
 * details (JSONB) examples:
 *   STATUS_CHANGED  → {"from": "TO_DO", "to": "IN_PROGRESS"}
 *   TASK_ASSIGNED   → {"assignedTo": 5, "assignedBy": 1}
 *   PROGRESS_UPDATED → {"from": 30, "to": 75}
 *
 * ip_address + user_agent: security audit and session tracking.
 */
@Entity
@Table(name = "activity_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ActivityLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "action", nullable = false, length = 100)
    private String action;

    @Column(name = "entity_type", nullable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false)
    private Long entityId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "details", columnDefinition = "jsonb")
    private Map<String, Object> details;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;

    @Column(name = "user_agent", columnDefinition = "TEXT")
    private String userAgent;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
