//package com.workanalytics.backend.repository;
//
//import com.workanalytics.backend.entity.Project;
//import com.workanalytics.backend.enums.ProjectStatus;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDateTime;
//import java.util.Optional;
//
//@Repository
//public interface ProjectRepository extends JpaRepository<Project, Long> {
//
//    Optional<Project> findByIdAndDeletedAtIsNull(Long id);
//
//    // -------------------------------------------------------------------------
//    // GET /projects
//    // MANAGER: all projects they manage
//    // EMPLOYEE: only projects they are a member of
//    // Both: filtered by status and search term
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT p FROM Project p
//        WHERE p.deletedAt IS NULL
//          AND p.manager.id = :managerId
//          AND (:status IS NULL OR p.status = :status)
//          AND (:search IS NULL
//               OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
//        ORDER BY p.createdAt DESC
//    """)
//    Page<Project> findAllByManagerFiltered(
//        @Param("managerId") Long          managerId,
//        @Param("status")    ProjectStatus status,
//        @Param("search")    String        search,
//        Pageable pageable
//    );
//
//    @Query("""
//        SELECT p FROM Project p
//        JOIN ProjectMember pm ON pm.project.id = p.id
//        WHERE p.deletedAt IS NULL
//          AND pm.user.id = :userId
//          AND (:status IS NULL OR p.status = :status )
//          AND (:search IS NULL
//               OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%')))
//        ORDER BY p.createdAt DESC
//    """)
//    Page<Project> findAllByMemberFiltered(
//        @Param("userId") Long          userId,
//        @Param("status") ProjectStatus status,
//        @Param("search") String        search,
//        Pageable pageable
//    );
//
//    // -------------------------------------------------------------------------
//    // Project statistics (GET /projects/{id}/statistics)
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.project.id = :projectId
//          AND t.deletedAt IS NULL
//          AND t.status = 'DONE'
//    """)
//    Long countCompletedTasks(@Param("projectId") Long projectId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.project.id = :projectId
//          AND t.deletedAt IS NULL
//          AND t.status = 'IN_PROGRESS'
//    """)
//    Long countInProgressTasks(@Param("projectId") Long projectId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.project.id = :projectId
//          AND t.deletedAt IS NULL
//          AND t.status = 'TO_DO'
//    """)
//    Long countPendingTasks(@Param("projectId") Long projectId);
//
//    @Query("""
//        SELECT COALESCE(SUM(wl.hours), 0) FROM WorkLog wl
//        WHERE wl.project.id = :projectId
//          AND wl.deletedAt IS NULL
//    """)
//    java.math.BigDecimal sumLoggedHoursByProject(@Param("projectId") Long projectId);
//
//    // -------------------------------------------------------------------------
//    // Dashboard dropdowns
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT p FROM Project p
//        WHERE p.deletedAt IS NULL
//          AND p.isArchived = false
//        ORDER BY p.name ASC
//    """)
//    java.util.List<Project> findAllActiveNotArchived();
//
//    // -------------------------------------------------------------------------
//    // Soft delete
//    // -------------------------------------------------------------------------
//
//    @Modifying
//    @Query("UPDATE Project p SET p.deletedAt = :now WHERE p.id = :id")
//    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
//}
package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.Project;
import com.workanalytics.backend.enums.ProjectStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

    Optional<Project> findByIdAndDeletedAtIsNull(Long id);

    // -------------------------------------------------------------------------
    // GET /projects
    // MANAGER: all projects they manage
    // EMPLOYEE: only projects they are a member of
    // Both: filtered by status and search term
    // -------------------------------------------------------------------------

    @Query("""
        SELECT p FROM Project p
        WHERE p.deletedAt IS NULL
          AND p.manager.id = :managerId
          AND (:status IS NULL OR p.status = :status)
          AND (:search IS NULL
               OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY p.createdAt DESC
    """)
    Page<Project> findAllByManagerFiltered(
            @Param("managerId") Long          managerId,
            @Param("status")    ProjectStatus status,
            @Param("search")    String        search,
            Pageable pageable
    );

    @Query("""
        SELECT p FROM Project p
        JOIN ProjectMember pm ON pm.project.id = p.id
        WHERE p.deletedAt IS NULL
          AND pm.user.id = :userId
          AND (:status IS NULL OR p.status = :status)
          AND (:search IS NULL
               OR LOWER(p.name) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY p.createdAt DESC
    """)
    Page<Project> findAllByMemberFiltered(
            @Param("userId") Long          userId,
            @Param("status") ProjectStatus status,
            @Param("search") String        search,
            Pageable pageable
    );

    // -------------------------------------------------------------------------
    // Project statistics (GET /projects/{id}/statistics)
    // -------------------------------------------------------------------------

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.project.id = :projectId
          AND t.deletedAt IS NULL
          AND t.status = 'DONE'
    """)
    Long countCompletedTasks(@Param("projectId") Long projectId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.project.id = :projectId
          AND t.deletedAt IS NULL
          AND t.status = 'IN_PROGRESS'
    """)
    Long countInProgressTasks(@Param("projectId") Long projectId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.project.id = :projectId
          AND t.deletedAt IS NULL
          AND t.status = 'TO_DO'
    """)
    Long countPendingTasks(@Param("projectId") Long projectId);

    @Query("""
        SELECT COALESCE(SUM(wl.hours), 0) FROM WorkLog wl
        WHERE wl.project.id = :projectId
          AND wl.deletedAt IS NULL
    """)
    java.math.BigDecimal sumLoggedHoursByProject(@Param("projectId") Long projectId);

    // -------------------------------------------------------------------------
    // Dashboard dropdowns
    // -------------------------------------------------------------------------

    @Query("""
        SELECT p FROM Project p
        WHERE p.deletedAt IS NULL
          AND p.isArchived = false
        ORDER BY p.name ASC
    """)
    java.util.List<Project> findAllActiveNotArchived();

    // -------------------------------------------------------------------------
    // Soft delete
    // -------------------------------------------------------------------------

    @Modifying
    @Query("UPDATE Project p SET p.deletedAt = :now WHERE p.id = :id")
    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
}