////package com.workanalytics.backend.repository;
////
////import com.workanalytics.backend.entity.Task;
////import com.workanalytics.backend.enums.PriorityLevel;
////import com.workanalytics.backend.enums.TaskStatus;
////import com.workanalytics.backend.enums.TaskType;
////import org.springframework.data.domain.Page;
////import org.springframework.data.domain.Pageable;
////import org.springframework.data.jpa.repository.JpaRepository;
////import org.springframework.data.jpa.repository.Modifying;
////import org.springframework.data.jpa.repository.Query;
////import org.springframework.data.repository.query.Param;
////import org.springframework.stereotype.Repository;
////
////import java.time.LocalDateTime;
////import java.util.List;
////import java.util.Optional;
////
////@Repository
////public interface TaskRepository extends JpaRepository<Task, Long> {
////
////    Optional<Task> findByIdAndDeletedAtIsNull(Long id);
////
////    // -------------------------------------------------------------------------
////    // GET /tasks — full filtered + paginated listing
////    // All params are optional; null means "no filter on this field"
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT t FROM Task t
////        WHERE t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////          AND (:projectId   IS NULL OR t.project.id      = :projectId)
////          AND (:assignedTo  IS NULL OR t.assignedTo.id   = :assignedTo)
////          AND (:status      IS NULL OR t.status          = :status)
////          AND (:type        IS NULL OR t.type            = :type)
////          AND (:priority    IS NULL OR t.priority        = :priority)
////          AND (:search      IS NULL
////               OR LOWER(t.title)       LIKE LOWER(CONCAT('%', :search, '%'))
////               OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))
////        ORDER BY t.orderIndex ASC, t.createdAt DESC
////    """)
////    Page<Task> findAllFiltered(
////        @Param("projectId")  Long         projectId,
////        @Param("assignedTo") Long         assignedTo,
////        @Param("status")     TaskStatus   status,
////        @Param("type")       TaskType     type,
////        @Param("priority")   PriorityLevel priority,
////        @Param("search")     String       search,
////        Pageable pageable
////    );
////
////    // -------------------------------------------------------------------------
////    // Subtasks for a given parent task
////    // -------------------------------------------------------------------------
////
////    List<Task> findByParentTaskIdAndDeletedAtIsNullOrderByOrderIndexAsc(Long parentTaskId);
////
////    // -------------------------------------------------------------------------
////    // Project detail screen — all top-level tasks in a project
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT t FROM Task t
////        WHERE t.project.id = :projectId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////        ORDER BY t.orderIndex ASC, t.createdAt DESC
////    """)
////    List<Task> findTopLevelTasksByProject(@Param("projectId") Long projectId);
////
////    // -------------------------------------------------------------------------
////    // Dashboard — recent tasks for current user
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT t FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////        ORDER BY t.updatedAt DESC
////    """)
////    List<Task> findRecentByAssignedUser(@Param("userId") Long userId, Pageable pageable);
////
////    // -------------------------------------------------------------------------
////    // Dashboard stats
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////    """)
////    Long countTotalByUser(@Param("userId") Long userId);
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////          AND t.status = 'DONE'
////    """)
////    Long countCompletedByUser(@Param("userId") Long userId);
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////          AND t.status = 'IN_PROGRESS'
////    """)
////    Long countInProgressByUser(@Param("userId") Long userId);
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////          AND t.status = 'TO_DO'
////    """)
////    Long countPendingByUser(@Param("userId") Long userId);
////
////    // -------------------------------------------------------------------------
////    // Priority breakdown for dashboard chart
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT t.priority, COUNT(t) FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////          AND t.status <> 'DONE'
////        GROUP BY t.priority
////    """)
////    List<Object[]> countActivePriorityBreakdownByUser(@Param("userId") Long userId);
////
////    // -------------------------------------------------------------------------
////    // Team performance — all tasks across team for a manager's projects
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.project.manager.id = :managerId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////    """)
////    Long countTotalTasksByManager(@Param("managerId") Long managerId);
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.project.manager.id = :managerId
////          AND t.deletedAt IS NULL
////          AND t.parentTask IS NULL
////          AND t.status = 'DONE'
////    """)
////    Long countCompletedTasksByManager(@Param("managerId") Long managerId);
////
////    // -------------------------------------------------------------------------
////    // Achievement criteria evaluation
////    // -------------------------------------------------------------------------
////
////    @Query("""
////        SELECT COUNT(t) FROM Task t
////        WHERE t.assignedTo.id = :userId
////          AND t.status = 'DONE'
////          AND t.deletedAt IS NULL
////          AND DATE(t.completedDate) = CURRENT_DATE
////    """)
////    Long countTasksCompletedTodayByUser(@Param("userId") Long userId);
////
////    // -------------------------------------------------------------------------
////    // Soft delete
////    // -------------------------------------------------------------------------
////
////    @Modifying
////    @Query("UPDATE Task t SET t.deletedAt = :now WHERE t.id = :id")
////    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
////
////    // Cascade soft-delete subtasks when parent is deleted
////    @Modifying
////    @Query("UPDATE Task t SET t.deletedAt = :now WHERE t.parentTask.id = :parentId AND t.deletedAt IS NULL")
////    void softDeleteSubtasksByParentId(@Param("parentId") Long parentId, @Param("now") LocalDateTime now);
////}
//
//package com.workanalytics.backend.repository;
//
//import com.workanalytics.backend.entity.Task;
//import com.workanalytics.backend.enums.PriorityLevel;
//import com.workanalytics.backend.enums.TaskStatus;
//import com.workanalytics.backend.enums.TaskType;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;
//import org.springframework.stereotype.Repository;
//
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.Optional;
//
//@Repository
//public interface TaskRepository extends JpaRepository<Task, Long> {
//
//    Optional<Task> findByIdAndDeletedAtIsNull(Long id);
//
//    // -------------------------------------------------------------------------
//    // GET /tasks — full filtered + paginated listing
//    // All params are optional; null means "no filter on this field"
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT t FROM Task t
//        WHERE t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//          AND (:projectId   IS NULL OR t.project.id      = :projectId)
//          AND (:assignedTo  IS NULL OR t.assignedTo.id   = :assignedTo)
//          AND (:status      IS NULL OR t.status          = :status)
//          AND (:type        IS NULL OR t.type            = :type)
//          AND (:priority    IS NULL OR t.priority        = :priority)
//          AND (:search      IS NULL
//               OR LOWER(t.title)       LIKE LOWER(CONCAT('%', :search, '%'))
//               OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))
//        ORDER BY t.orderIndex ASC, t.createdAt DESC
//    """)
//    Page<Task> findAllFiltered(
//            @Param("projectId")  Long         projectId,
//            @Param("assignedTo") Long         assignedTo,
//            @Param("status")     TaskStatus   status,
//            @Param("type")       TaskType     type,
//            @Param("priority")   PriorityLevel priority,
//            @Param("search")     String       search,
//            Pageable pageable
//    );
//
//    // -------------------------------------------------------------------------
//    // Subtasks for a given parent task
//    // -------------------------------------------------------------------------
//
//    List<Task> findByParentTaskIdAndDeletedAtIsNullOrderByOrderIndexAsc(Long parentTaskId);
//
//    // -------------------------------------------------------------------------
//    // Project detail screen — all top-level tasks in a project
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT t FROM Task t
//        WHERE t.project.id = :projectId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//        ORDER BY t.orderIndex ASC, t.createdAt DESC
//    """)
//    List<Task> findTopLevelTasksByProject(@Param("projectId") Long projectId);
//
//    // -------------------------------------------------------------------------
//    // Dashboard — recent tasks for current user
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT t FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//        ORDER BY t.updatedAt DESC
//    """)
//    List<Task> findRecentByAssignedUser(@Param("userId") Long userId, Pageable pageable);
//
//    // -------------------------------------------------------------------------
//    // Dashboard stats
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//    """)
//    Long countTotalByUser(@Param("userId") Long userId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//          AND t.status = 'DONE'
//    """)
//    Long countCompletedByUser(@Param("userId") Long userId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//          AND t.status = 'IN_PROGRESS'
//    """)
//    Long countInProgressByUser(@Param("userId") Long userId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//          AND t.status = 'TO_DO'
//    """)
//    Long countPendingByUser(@Param("userId") Long userId);
//
//    // -------------------------------------------------------------------------
//    // Priority breakdown for dashboard chart
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT t.priority, COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//          AND t.status <> 'DONE'
//        GROUP BY t.priority
//    """)
//    List<Object[]> countActivePriorityBreakdownByUser(@Param("userId") Long userId);
//
//    // -------------------------------------------------------------------------
//    // Team performance — all tasks across team for a manager's projects
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.project.manager.id = :managerId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//    """)
//    Long countTotalTasksByManager(@Param("managerId") Long managerId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.project.manager.id = :managerId
//          AND t.deletedAt IS NULL
//          AND t.parentTask IS NULL
//          AND t.status = 'DONE'
//    """)
//    Long countCompletedTasksByManager(@Param("managerId") Long managerId);
//
//    // -------------------------------------------------------------------------
//    // Achievement criteria evaluation
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.status = 'DONE'
//          AND t.deletedAt IS NULL
//          AND t.completedDate >= :startOfDay
//          AND t.completedDate < :endOfDay
//    """)
//    Long countTasksCompletedTodayByUser(
//            @Param("userId")     Long          userId,
//            @Param("startOfDay") LocalDateTime startOfDay,
//            @Param("endOfDay")   LocalDateTime endOfDay);
//
//    // -------------------------------------------------------------------------
//    // Soft delete
//    // -------------------------------------------------------------------------
//
//    @Modifying
//    @Query("UPDATE Task t SET t.deletedAt = :now WHERE t.id = :id")
//    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
//
//    // Cascade soft-delete subtasks when parent is deleted
//    @Modifying
//    @Query("UPDATE Task t SET t.deletedAt = :now WHERE t.parentTask.id = :parentId AND t.deletedAt IS NULL")
//    void softDeleteSubtasksByParentId(@Param("parentId") Long parentId, @Param("now") LocalDateTime now);
//}
package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.Task;
import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.enums.TaskType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Optional<Task> findByIdAndDeletedAtIsNull(Long id);

    // -------------------------------------------------------------------------
    // GET /tasks — full filtered + paginated listing
    // All params are optional; null means "no filter on this field"
    // -------------------------------------------------------------------------

    @Query("""
        SELECT t FROM Task t
        WHERE t.deletedAt IS NULL
          AND t.parentTask IS NULL
          AND (:projectId   IS NULL OR t.project.id      = :projectId)
          AND (:assignedTo  IS NULL OR t.assignedTo.id   = :assignedTo)
          AND (:status      IS NULL OR t.status          = :status)
          AND (:type        IS NULL OR t.type            = :type)
          AND (:priority    IS NULL OR t.priority        = :priority)
          AND (:search      IS NULL
               OR LOWER(t.title)       LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
               OR LOWER(t.description) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%')))
        ORDER BY t.orderIndex ASC, t.createdAt DESC
    """)
    Page<Task> findAllFiltered(
            @Param("projectId")  Long         projectId,
            @Param("assignedTo") Long         assignedTo,
            @Param("status")     TaskStatus   status,
            @Param("type")       TaskType     type,
            @Param("priority")   PriorityLevel priority,
            @Param("search")     String       search,
            Pageable pageable
    );

    // -------------------------------------------------------------------------
    // Subtasks for a given parent task
    // -------------------------------------------------------------------------

    List<Task> findByParentTaskIdAndDeletedAtIsNullOrderByOrderIndexAsc(Long parentTaskId);

    // -------------------------------------------------------------------------
    // Project detail screen — all top-level tasks in a project
    // -------------------------------------------------------------------------

    @Query("""
        SELECT t FROM Task t
        WHERE t.project.id = :projectId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
        ORDER BY t.orderIndex ASC, t.createdAt DESC
    """)
    List<Task> findTopLevelTasksByProject(@Param("projectId") Long projectId);

    // -------------------------------------------------------------------------
    // Dashboard — recent tasks for current user
    // -------------------------------------------------------------------------

    @Query("""
        SELECT t FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
        ORDER BY t.updatedAt DESC
    """)
    List<Task> findRecentByAssignedUser(@Param("userId") Long userId, Pageable pageable);

    // -------------------------------------------------------------------------
    // Dashboard stats
    // -------------------------------------------------------------------------

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
    """)
    Long countTotalByUser(@Param("userId") Long userId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
          AND t.status = 'DONE'
    """)
    Long countCompletedByUser(@Param("userId") Long userId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
          AND t.status = 'IN_PROGRESS'
    """)
    Long countInProgressByUser(@Param("userId") Long userId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
          AND t.status = 'TO_DO'
    """)
    Long countPendingByUser(@Param("userId") Long userId);

    // -------------------------------------------------------------------------
    // Priority breakdown for dashboard chart
    // -------------------------------------------------------------------------

    @Query("""
        SELECT t.priority, COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
          AND t.status <> 'DONE'
        GROUP BY t.priority
    """)
    List<Object[]> countActivePriorityBreakdownByUser(@Param("userId") Long userId);

    // -------------------------------------------------------------------------
    // Team performance — all tasks across team for a manager's projects
    // -------------------------------------------------------------------------

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.project.manager.id = :managerId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
    """)
    Long countTotalTasksByManager(@Param("managerId") Long managerId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.project.manager.id = :managerId
          AND t.deletedAt IS NULL
          AND t.parentTask IS NULL
          AND t.status = 'DONE'
    """)
    Long countCompletedTasksByManager(@Param("managerId") Long managerId);

    // -------------------------------------------------------------------------
    // Achievement criteria evaluation
    // -------------------------------------------------------------------------

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.status = 'DONE'
          AND t.deletedAt IS NULL
          AND t.completedDate >= :startOfDay
          AND t.completedDate < :endOfDay
    """)
    Long countTasksCompletedTodayByUser(
            @Param("userId")     Long          userId,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay")   LocalDateTime endOfDay);

    // -------------------------------------------------------------------------
    // Soft delete
    // -------------------------------------------------------------------------

    @Modifying
    @Query("UPDATE Task t SET t.deletedAt = :now WHERE t.id = :id")
    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);

    // Cascade soft-delete subtasks when parent is deleted
    @Modifying
    @Query("UPDATE Task t SET t.deletedAt = :now WHERE t.parentTask.id = :parentId AND t.deletedAt IS NULL")
    void softDeleteSubtasksByParentId(@Param("parentId") Long parentId, @Param("now") LocalDateTime now);
}