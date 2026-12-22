package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.WorkLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WorkLogRepository extends JpaRepository<WorkLog, Long> {

    Optional<WorkLog> findByIdAndDeletedAtIsNull(Long id);

    // Ownership check before update/delete
    Optional<WorkLog> findByIdAndUserIdAndDeletedAtIsNull(Long id, Long userId);

    // -------------------------------------------------------------------------
    // GET /work-logs — filtered + paginated
    // All params nullable — null means no filter on that field
    // -------------------------------------------------------------------------

    @Query("""
        SELECT wl FROM WorkLog wl
        WHERE wl.deletedAt IS NULL
          AND (:userId     IS NULL OR wl.user.id    = :userId)
          AND (:projectId  IS NULL OR wl.project.id = :projectId)
          AND (:taskId     IS NULL OR wl.task.id    = :taskId)
          AND (:startDate  IS NULL OR wl.logDate   >= :startDate)
          AND (:endDate    IS NULL OR wl.logDate   <= :endDate)
        ORDER BY wl.logDate DESC, wl.createdAt DESC
    """)
    Page<WorkLog> findAllFiltered(
        @Param("userId")    Long      userId,
        @Param("projectId") Long      projectId,
        @Param("taskId")    Long      taskId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate")   LocalDate endDate,
        Pageable pageable
    );

    // -------------------------------------------------------------------------
    // GET /work-logs/summary — total hours in date range per user
    // -------------------------------------------------------------------------

    @Query("""
    SELECT COALESCE(SUM(wl.hours), 0) FROM WorkLog wl
    WHERE wl.user.id = :userId
      AND wl.deletedAt IS NULL
      AND (CAST(:startDate AS date) IS NULL OR wl.logDate >= :startDate)
      AND (CAST(:endDate   AS date) IS NULL OR wl.logDate <= :endDate)
""")
    BigDecimal sumHoursByUserAndDateRange(
        @Param("userId")    Long      userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate")   LocalDate endDate
    );

    // -------------------------------------------------------------------------
    // Dashboard — weekly progress chart (hours per day for current week)
    // -------------------------------------------------------------------------

    @Query("""
        SELECT wl.logDate, SUM(wl.hours) FROM WorkLog wl
        WHERE wl.user.id = :userId
          AND wl.deletedAt IS NULL
          AND wl.logDate BETWEEN :startDate AND :endDate
        GROUP BY wl.logDate
        ORDER BY wl.logDate ASC
    """)
    List<Object[]> sumHoursByDayForUser(
        @Param("userId")    Long      userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate")   LocalDate endDate
    );

    // -------------------------------------------------------------------------
    // Team performance — hours per user in date range (GET /team/performance)
    // -------------------------------------------------------------------------

    @Query("""
        SELECT wl.user.id, SUM(wl.hours) FROM WorkLog wl
        WHERE wl.project.manager.id = :managerId
          AND wl.deletedAt IS NULL
          AND (:startDate IS NULL OR wl.logDate >= :startDate)
          AND (:endDate   IS NULL OR wl.logDate <= :endDate)
        GROUP BY wl.user.id
    """)
    List<Object[]> sumHoursByUserForManager(
        @Param("managerId") Long      managerId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate")   LocalDate endDate
    );

    // -------------------------------------------------------------------------
    // Reports — timesheet export (GET /reports/timesheet)
    // -------------------------------------------------------------------------

    @Query("""
        SELECT wl FROM WorkLog wl
        WHERE wl.user.id = :userId
          AND wl.deletedAt IS NULL
          AND wl.logDate BETWEEN :startDate AND :endDate
        ORDER BY wl.logDate ASC
    """)
    List<WorkLog> findForTimesheet(
        @Param("userId")    Long      userId,
        @Param("startDate") LocalDate startDate,
        @Param("endDate")   LocalDate endDate
    );

    // -------------------------------------------------------------------------
    // Soft delete
    // -------------------------------------------------------------------------

    @Modifying
    @Query("UPDATE WorkLog wl SET wl.deletedAt = :now WHERE wl.id = :id")
    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
}
