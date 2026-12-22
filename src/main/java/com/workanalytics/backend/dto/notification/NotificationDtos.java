package com.workanalytics.backend.dto.notification;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.NotificationType;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * All Notification-related DTOs.
 * Covers: GET /notifications, PATCH /notifications/{id}/read,
 *         PATCH /notifications/read-all, DELETE /notifications/{id},
 *         GET /notifications/settings
 */
public class NotificationDtos {

    // -------------------------------------------------------------------------
    // Notification Response  —  GET /notifications
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class NotificationResponse {
        private Long id;
        private NotificationType type;
        private String title;
        private String message;
        private Map<String, Object> data;   // e.g. {"taskId": 5, "projectId": 1}
        private Boolean isRead;
        private LocalDateTime readAt;
        private String timeAgo;             // "5m ago", "2h ago", "1d ago"
        private LocalDateTime createdAt;
    }

    // -------------------------------------------------------------------------
    // Notification List Response  —  wraps list + unread count
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class NotificationListResponse {
        private List<NotificationResponse> notifications;
        private Long unreadCount;
    }
}
