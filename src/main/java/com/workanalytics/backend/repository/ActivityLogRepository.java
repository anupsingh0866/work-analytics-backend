package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.ActivityLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    // -------------------------------------------------------------------------
    // GET /profile/activity — current user's activity feed, paginated
    // -------------------------------------------------------------------------

    Page<ActivityLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);

    // -------------------------------------------------------------------------
    // Task detail — activity timeline for a specific task
    // -------------------------------------------------------------------------

    @Query("""
        SELECT al FROM ActivityLog al
        WHERE al.entityType = 'TASK'
          AND al.entityId = :taskId
        ORDER BY al.createdAt ASC
    """)
    List<ActivityLog> findByTaskId(@Param("taskId") Long taskId);

    // -------------------------------------------------------------------------
    // Dashboard — recent team activity feed
    // Fetches last N actions across all users in a manager's projects
    // -------------------------------------------------------------------------

    @Query("""
        SELECT al FROM ActivityLog al
        WHERE al.user.id IN (
            SELECT pm.user.id FROM ProjectMember pm
            WHERE pm.project.manager.id = :managerId
        )
        ORDER BY al.createdAt DESC
    """)
    List<ActivityLog> findRecentTeamActivity(
        @Param("managerId") Long managerId,
        Pageable pageable
    );

    // -------------------------------------------------------------------------
    // GET /profile/activity for EMPLOYEE — own activity only
    // -------------------------------------------------------------------------

    @Query("""
        SELECT al FROM ActivityLog al
        WHERE al.user.id = :userId
        ORDER BY al.createdAt DESC
    """)
    List<ActivityLog> findRecentByUser(@Param("userId") Long userId, Pageable pageable);
}
