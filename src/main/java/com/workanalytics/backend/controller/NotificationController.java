package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.notification.NotificationDtos;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.NotificationService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * GET    /api/v1/notifications                      — paginated list + unread count
 * PATCH  /api/v1/notifications/{id}/read            — mark one as read
 * PATCH  /api/v1/notifications/read-all             — mark all as read
 * DELETE /api/v1/notifications/{id}                 — delete notification
 * GET    /api/v1/notifications/unread-count         — count for bell badge
 *
 * Note: /read-all and /unread-count must come before /{id} to avoid path conflict.
 */
@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;
    private final SecurityUtil        securityUtil;

    // GET /api/v1/notifications/unread-count  — lightweight for bell badge polling
    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getUnreadCount(callerId)));
    }

    // PATCH /api/v1/notifications/read-all
    @PatchMapping("/read-all")
    public ResponseEntity<ApiResponse<String>> markAllAsRead(
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        notificationService.markAllAsRead(callerId);
        return ResponseEntity.ok(ApiResponse.ok("All notifications marked as read"));
    }

    // GET /api/v1/notifications?page=1&limit=20&unreadOnly=false
    @GetMapping
    public ResponseEntity<ApiResponse<NotificationDtos.NotificationListResponse>> getNotifications(
            @RequestParam(defaultValue = "1")     int     page,
            @RequestParam(defaultValue = "20")    int     limit,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getNotifications(callerId, unreadOnly, page, limit)));
    }

    // PATCH /api/v1/notifications/{id}/read
    @PatchMapping("/{id}/read")
    public ResponseEntity<ApiResponse<String>> markAsRead(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        notificationService.markAsRead(id, callerId);
        return ResponseEntity.ok(ApiResponse.ok("Notification marked as read"));
    }

    // DELETE /api/v1/notifications/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteNotification(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        notificationService.deleteNotification(id, callerId);
        return ResponseEntity.ok(ApiResponse.ok("Notification deleted"));
    }
}
