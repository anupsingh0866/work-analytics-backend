package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.PerformanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface PerformanceHistoryRepository extends JpaRepository<PerformanceHistory, Long> {

    // Upsert safety check — unique constraint (user_id, period_type, period_date)
    Optional<PerformanceHistory> findByUserIdAndPeriodTypeAndPeriodDate(
        Long userId, String periodType, LocalDate periodDate
    );

    // GET /profile/performance?period=YEAR — last 12 monthly snapshots
    @Query("""
        SELECT ph FROM PerformanceHistory ph
        WHERE ph.user.id = :userId
          AND ph.periodType = :periodType
        ORDER BY ph.periodDate DESC
    """)
    List<PerformanceHistory> findByUserIdAndPeriodTypeOrderByDateDesc(
        @Param("userId")     Long   userId,
        @Param("periodType") String periodType,
        org.springframework.data.domain.Pageable pageable
    );

    // GET /dashboard/user-analytics — last N snapshots for chart
    @Query("""
        SELECT ph FROM PerformanceHistory ph
        WHERE ph.user.id = :userId
          AND ph.periodType = 'MONTHLY'
          AND ph.periodDate >= :since
        ORDER BY ph.periodDate ASC
    """)
    List<PerformanceHistory> findMonthlyHistorySince(
        @Param("userId") Long      userId,
        @Param("since")  LocalDate since
    );

    // Team performance comparison — latest monthly score per user in a project
    @Query("""
        SELECT ph FROM PerformanceHistory ph
        WHERE ph.user.id IN (
            SELECT pm.user.id FROM ProjectMember pm
            WHERE pm.project.id = :projectId
        )
        AND ph.periodType = 'MONTHLY'
        AND ph.periodDate = (
            SELECT MAX(ph2.periodDate) FROM PerformanceHistory ph2
            WHERE ph2.user.id = ph.user.id AND ph2.periodType = 'MONTHLY'
        )
    """)
    List<PerformanceHistory> findLatestMonthlyScoresForProject(
        @Param("projectId") Long projectId
    );
}
