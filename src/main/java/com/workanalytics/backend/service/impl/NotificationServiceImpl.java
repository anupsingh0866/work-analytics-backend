package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.notification.NotificationDtos;
import com.workanalytics.backend.entity.Notification;
import com.workanalytics.backend.entity.User;
import com.workanalytics.backend.enums.NotificationType;
import com.workanalytics.backend.repository.NotificationRepository;
import com.workanalytics.backend.repository.UserRepository;
import com.workanalytics.backend.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    // ── Internal delivery ────────────────────────────────────────────────────

    @Override
    @Transactional
    public void send(Long userId, NotificationType type, String title,
                     String message, Map<String, Object> data) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElse(null);
        if (user == null) {
            log.warn("Notification skipped — user {} not found", userId);
            return;
        }
        Notification n = Notification.builder()
                .user(user)
                .type(type)
                .title(title)
                .message(message)
                .data(data)
                .isRead(false)
                .build();
        notificationRepository.save(n);
    }

    @Override
    @Transactional
    public void sendToMany(Iterable<Long> userIds, NotificationType type,
                           String title, String message, Map<String, Object> data) {
        userIds.forEach(uid -> send(uid, type, title, message, data));
    }

    // ── API ──────────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public NotificationDtos.NotificationListResponse getNotifications(
            Long userId, boolean unreadOnly, int page, int limit) {

        Page<Notification> pageResult = notificationRepository.findByUserFiltered(
                userId, unreadOnly, PageRequest.of(page - 1, limit));

        List<NotificationDtos.NotificationResponse> items = pageResult.getContent()
                .stream()
                .map(this::toResponse)
                .toList();

        long unreadCount = notificationRepository.countByUserIdAndIsReadFalse(userId);

        return NotificationDtos.NotificationListResponse.builder()
                .notifications(items)
                .unreadCount(unreadCount)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Long getUnreadCount(Long userId) {
        return notificationRepository.countByUserIdAndIsReadFalse(userId);
    }

    @Override
    @Transactional
    public void markAsRead(Long notificationId, Long userId) {
        notificationRepository.markAsRead(notificationId, userId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void markAllAsRead(Long userId) {
        notificationRepository.markAllAsReadByUserId(userId, LocalDateTime.now());
    }

    @Override
    @Transactional
    public void deleteNotification(Long notificationId, Long userId) {
        notificationRepository.deleteByIdAndUserId(notificationId, userId);
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private NotificationDtos.NotificationResponse toResponse(Notification n) {
        return NotificationDtos.NotificationResponse.builder()
                .id(n.getId())
                .type(n.getType())
                .title(n.getTitle())
                .message(n.getMessage())
                .data(n.getData())
                .isRead(n.getIsRead())
                .readAt(n.getReadAt())
                .timeAgo(timeAgo(n.getCreatedAt()))
                .createdAt(n.getCreatedAt())
                .build();
    }

    private String timeAgo(LocalDateTime time) {
        if (time == null) return "";
        Duration d = Duration.between(time, LocalDateTime.now());
        if (d.toMinutes() < 1)  return "just now";
        if (d.toMinutes() < 60) return d.toMinutes() + "m ago";
        if (d.toHours()   < 24) return d.toHours()   + "h ago";
        return d.toDays() + "d ago";
    }
}
