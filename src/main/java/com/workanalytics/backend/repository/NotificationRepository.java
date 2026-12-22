package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.Notification;
import com.workanalytics.backend.enums.NotificationType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // -------------------------------------------------------------------------
    // GET /notifications — paginated, optionally unread only
    // -------------------------------------------------------------------------

    @Query("""
        SELECT n FROM Notification n
        WHERE n.user.id = :userId
          AND (:unreadOnly = false OR n.isRead = false)
        ORDER BY n.createdAt DESC
    """)
    Page<Notification> findByUserFiltered(
        @Param("userId")     Long    userId,
        @Param("unreadOnly") boolean unreadOnly,
        Pageable pageable
    );

    // Unread count for the bell badge in dashboard header
    long countByUserIdAndIsReadFalse(Long userId);

    // -------------------------------------------------------------------------
    // PATCH /notifications/{id}/read
    // -------------------------------------------------------------------------

    @Modifying
    @Query("""
        UPDATE Notification n
        SET n.isRead = true, n.readAt = :now
        WHERE n.id = :id AND n.user.id = :userId
    """)
    void markAsRead(
        @Param("id")     Long          id,
        @Param("userId") Long          userId,
        @Param("now")    LocalDateTime now
    );

    // -------------------------------------------------------------------------
    // PATCH /notifications/read-all
    // -------------------------------------------------------------------------

    @Modifying
    @Query("""
        UPDATE Notification n
        SET n.isRead = true, n.readAt = :now
        WHERE n.user.id = :userId AND n.isRead = false
    """)
    void markAllAsReadByUserId(
        @Param("userId") Long          userId,
        @Param("now")    LocalDateTime now
    );

    // -------------------------------------------------------------------------
    // DELETE /notifications/{id}
    // -------------------------------------------------------------------------

    @Modifying
    @Query("DELETE FROM Notification n WHERE n.id = :id AND n.user.id = :userId")
    void deleteByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    // -------------------------------------------------------------------------
    // Cleanup job — remove old read notifications (keep last 90 days)
    // -------------------------------------------------------------------------

    @Modifying
    @Query("""
        DELETE FROM Notification n
        WHERE n.isRead = true AND n.createdAt < :cutoff
    """)
    void deleteOldReadNotifications(@Param("cutoff") LocalDateTime cutoff);
}
