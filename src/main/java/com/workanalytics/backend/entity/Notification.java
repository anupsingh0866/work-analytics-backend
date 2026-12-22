//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.NotificationType;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.JdbcTypeCode;
//import org.hibernate.type.SqlTypes;
//
//import java.time.LocalDateTime;
//import java.util.Map;
//
///**
// * Maps to: notifications table (V5 migration)
// *
// * data (JSONB): flexible payload stored as Map<String, Object>.
// * Examples:
// *   TASK_ASSIGNED    → {"taskId": 5, "projectId": 1}
// *   COMMENT_ADDED    → {"taskId": 5, "commentId": 12}
// *   ACHIEVEMENT_UNLOCKED → {"achievementId": 3, "xpAwarded": 100}
// *
// * read_at: set when user marks as read — useful for "time to read" analytics later.
// */
//@Entity
//@Table(name = "notifications")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Notification {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "type", nullable = false, columnDefinition = "notification_type")
//    private NotificationType type;
//
//    @Column(name = "title", nullable = false, length = 255)
//    private String title;
//
//    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
//    private String message;
//
//    /**
//     * JSONB column — Hibernate maps it to Map<String, Object>.
//     * GIN index on this column allows fast @> queries (defined in V5 migration).
//     */
//    @JdbcTypeCode(SqlTypes.JSON)
//    @Column(name = "data", columnDefinition = "jsonb")
//    private Map<String, Object> data;
//
//    @Column(name = "is_read", nullable = false)
//    @Builder.Default
//    private Boolean isRead = false;
//
//    @Column(name = "read_at")
//    private LocalDateTime readAt;
//
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//
//    // -------------------------------------------------------------------------
//    // Helpers
//    // -------------------------------------------------------------------------
//
//    public void markAsRead() {
//        this.isRead = true;
//        this.readAt = LocalDateTime.now();
//    }
//}

package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.NotificationType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Maps to: notifications table (V5 migration)
 *
 * data (JSONB): flexible payload stored as Map<String, Object>.
 * Examples:
 *   TASK_ASSIGNED    → {"taskId": 5, "projectId": 1}
 *   COMMENT_ADDED    → {"taskId": 5, "commentId": 12}
 *   ACHIEVEMENT_UNLOCKED → {"achievementId": 3, "xpAwarded": 100}
 *
 * read_at: set when user marks as read — useful for "time to read" analytics later.
 */
@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    /**
     * JSONB column — Hibernate maps it to Map<String, Object>.
     * GIN index on this column allows fast @> queries (defined in V5 migration).
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "data", columnDefinition = "jsonb")
    private Map<String, Object> data;

    @Column(name = "is_read", nullable = false)
    private Boolean isRead = false;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public void markAsRead() {
        this.isRead = true;
        this.readAt = LocalDateTime.now();
    }
}
