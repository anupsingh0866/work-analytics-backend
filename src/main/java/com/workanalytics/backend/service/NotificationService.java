package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.notification.NotificationDtos;
import com.workanalytics.backend.enums.NotificationType;

import java.util.Map;

public interface NotificationService {

    // ── Delivery (called internally by other services) ──────────────────────
    void send(Long userId, NotificationType type, String title,
              String message, Map<String, Object> data);

    void sendToMany(Iterable<Long> userIds, NotificationType type,
                    String title, String message, Map<String, Object> data);

    // ── API endpoints ────────────────────────────────────────────────────────
    NotificationDtos.NotificationListResponse getNotifications(
            Long userId, boolean unreadOnly, int page, int limit);

    Long getUnreadCount(Long userId);
    void markAsRead(Long notificationId, Long userId);
    void markAllAsRead(Long userId);
    void deleteNotification(Long notificationId, Long userId);
}
