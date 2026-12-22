//package com.workanalytics.backend.repository;
//
//import com.workanalytics.backend.entity.User;
//import com.workanalytics.backend.enums.UserRole;
//import com.workanalytics.backend.enums.UserStatus;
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
//public interface UserRepository extends JpaRepository<User, Long> {
//
//    // -------------------------------------------------------------------------
//    // Auth & lookup
//    // -------------------------------------------------------------------------
//
//    Optional<User> findByEmailAndDeletedAtIsNull(String email);
//
//    Optional<User> findByIdAndDeletedAtIsNull(Long id);
//
//    boolean existsByEmail(String email);
//
//    Optional<User> findByResetTokenAndDeletedAtIsNull(String resetToken);
//
//    // -------------------------------------------------------------------------
//    // Paginated listing (GET /users)
//    // Supports search by name/email, filter by role and status.
//    // Excludes soft-deleted users.
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT u FROM User u
//        WHERE u.deletedAt IS NULL
//          AND (:role IS NULL OR u.role = :role)
//          AND (:status IS NULL OR u.status = :status)
//          AND (
//            :search IS NULL
//            OR LOWER(u.name)  LIKE LOWER(CONCAT('%', :search, '%'))
//            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :search, '%'))
//          )
//        ORDER BY u.createdAt DESC
//    """)
//    Page<User> findAllFiltered(
//            @Param("role")   UserRole   role,
//            @Param("status") UserStatus status,
//            @Param("search") String     search,
//            Pageable pageable
//    );
//
//    // -------------------------------------------------------------------------
//    // User Management screen — all active users for dropdowns
//    // -------------------------------------------------------------------------
//
//    List<User> findByIsActiveTrueAndDeletedAtIsNullOrderByNameAsc();
//
//    @Query("""
//        SELECT u FROM User u
//        WHERE u.deletedAt IS NULL
//          AND u.isActive = true
//          AND u.role IN ('MANAGER', 'ADMIN')
//        ORDER BY u.name ASC
//    """)
//    List<User> findAllActiveManagers();
//
//    @Query("""
//        SELECT u FROM User u
//        WHERE u.deletedAt IS NULL
//          AND u.isActive = true
//          AND u.role = 'EMPLOYEE'
//        ORDER BY u.name ASC
//    """)
//    List<User> findAllActiveEmployees();
//
//    // -------------------------------------------------------------------------
//    // Team screen — members belonging to a specific project
//    // NOTE: JPQL does not support JOIN...ON across unrelated entities.
//    //       Using IN subquery instead.
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT u FROM User u
//        WHERE u.deletedAt IS NULL
//          AND u.id IN (
//              SELECT pm.user.id FROM ProjectMember pm
//              WHERE pm.project.id = :projectId
//          )
//        ORDER BY u.name ASC
//    """)
//    List<User> findByProjectId(@Param("projectId") Long projectId);
//
//    // -------------------------------------------------------------------------
//    // Dashboard analytics — task counts per user (used in GET /users response)
//    // -------------------------------------------------------------------------
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.status = 'DONE'
//    """)
//    Long countCompletedTasksByUserId(@Param("userId") Long userId);
//
//    @Query("""
//        SELECT COUNT(t) FROM Task t
//        WHERE t.assignedTo.id = :userId
//          AND t.deletedAt IS NULL
//          AND t.status <> 'DONE'
//    """)
//    Long countActiveTasksByUserId(@Param("userId") Long userId);
//
//    // -------------------------------------------------------------------------
//    // Soft delete & status updates
//    // -------------------------------------------------------------------------
//
//    @Modifying
//    @Query("UPDATE User u SET u.deletedAt = :now WHERE u.id = :id")
//    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);
//
//    @Modifying
//    @Query("UPDATE User u SET u.lastActive = :now WHERE u.id = :id")
//    void updateLastActive(@Param("id") Long id, @Param("now") LocalDateTime now);
//
//    @Modifying
//    @Query("UPDATE User u SET u.isActive = :active, u.status = :status WHERE u.id = :id")
//    void updateActiveStatus(
//            @Param("id")     Long       id,
//            @Param("active") Boolean    active,
//            @Param("status") UserStatus status
//    );
//
//    // -------------------------------------------------------------------------
//    // Password reset
//    // -------------------------------------------------------------------------
//
//    @Modifying
//    @Query("""
//        UPDATE User u
//        SET u.resetToken = :token, u.resetTokenExpiry = :expiry
//        WHERE u.id = :id
//    """)
//    void setResetToken(
//            @Param("id")     Long          id,
//            @Param("token")  String        token,
//            @Param("expiry") LocalDateTime expiry
//    );
//
//    @Modifying
//    @Query("""
//        UPDATE User u
//        SET u.passwordHash = :hash, u.resetToken = NULL, u.resetTokenExpiry = NULL
//        WHERE u.id = :id
//    """)
//    void updatePassword(@Param("id") Long id, @Param("hash") String hash);
//
//    // -------------------------------------------------------------------------
//    // Gamification
//    // -------------------------------------------------------------------------
//
//    @Modifying
//    @Query("""
//        UPDATE User u
//        SET u.xp = u.xp + :amount,
//            u.level = :level,
//            u.nextLevelXp = :nextLevelXp
//        WHERE u.id = :id
//    """)
//    void addXpAndUpdateLevel(
//            @Param("id")         Long    id,
//            @Param("amount")     Integer amount,
//            @Param("level")      Integer level,
//            @Param("nextLevelXp") Integer nextLevelXp
//    );
//
//    @Modifying
//    @Query("UPDATE User u SET u.performanceScore = :score WHERE u.id = :id")
//    void updatePerformanceScore(@Param("id") Long id, @Param("score") java.math.BigDecimal score);
//}

package com.workanalytics.backend.repository;

import com.workanalytics.backend.entity.User;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;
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
public interface UserRepository extends JpaRepository<User, Long> {

    // -------------------------------------------------------------------------
    // Auth & lookup
    // -------------------------------------------------------------------------

    Optional<User> findByEmailAndDeletedAtIsNull(String email);

    Optional<User> findByIdAndDeletedAtIsNull(Long id);

    boolean existsByEmail(String email);

    Optional<User> findByResetTokenAndDeletedAtIsNull(String resetToken);

    // -------------------------------------------------------------------------
    // Paginated listing (GET /users)
    // Supports search by name/email, filter by role and status.
    // Excludes soft-deleted users.
    // -------------------------------------------------------------------------

    @Query("""
        SELECT u FROM User u
        WHERE u.deletedAt IS NULL
          AND (:role IS NULL OR u.role = :role)
          AND (:status IS NULL OR u.status = :status)
          AND (
            :search IS NULL
            OR LOWER(u.name)  LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', CAST(:search AS string), '%'))
          )
        ORDER BY u.createdAt DESC
    """)
    Page<User> findAllFiltered(
            @Param("role")   UserRole   role,
            @Param("status") UserStatus status,
            @Param("search") String     search,
            Pageable pageable
    );

    // -------------------------------------------------------------------------
    // User Management screen — all active users for dropdowns
    // -------------------------------------------------------------------------

    List<User> findByIsActiveTrueAndDeletedAtIsNullOrderByNameAsc();

    @Query("""
        SELECT u FROM User u
        WHERE u.deletedAt IS NULL
          AND u.isActive = true
          AND u.role IN ('MANAGER', 'ADMIN')
        ORDER BY u.name ASC
    """)
    List<User> findAllActiveManagers();

    @Query("""
        SELECT u FROM User u
        WHERE u.deletedAt IS NULL
          AND u.isActive = true
          AND u.role = 'EMPLOYEE'
        ORDER BY u.name ASC
    """)
    List<User> findAllActiveEmployees();

    // -------------------------------------------------------------------------
    // Team screen — members belonging to a specific project
    // NOTE: JPQL does not support JOIN...ON across unrelated entities.
    //       Using IN subquery instead.
    // -------------------------------------------------------------------------

    @Query("""
        SELECT u FROM User u
        WHERE u.deletedAt IS NULL
          AND u.id IN (
              SELECT pm.user.id FROM ProjectMember pm
              WHERE pm.project.id = :projectId
          )
        ORDER BY u.name ASC
    """)
    List<User> findByProjectId(@Param("projectId") Long projectId);

    // -------------------------------------------------------------------------
    // Dashboard analytics — task counts per user (used in GET /users response)
    // -------------------------------------------------------------------------

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.status = 'DONE'
    """)
    Long countCompletedTasksByUserId(@Param("userId") Long userId);

    @Query("""
        SELECT COUNT(t) FROM Task t
        WHERE t.assignedTo.id = :userId
          AND t.deletedAt IS NULL
          AND t.status <> 'DONE'
    """)
    Long countActiveTasksByUserId(@Param("userId") Long userId);

    // -------------------------------------------------------------------------
    // Soft delete & status updates
    // -------------------------------------------------------------------------

    @Modifying
    @Query("UPDATE User u SET u.deletedAt = :now WHERE u.id = :id")
    void softDeleteById(@Param("id") Long id, @Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE User u SET u.lastActive = :now WHERE u.id = :id")
    void updateLastActive(@Param("id") Long id, @Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE User u SET u.isActive = :active, u.status = :status WHERE u.id = :id")
    void updateActiveStatus(
            @Param("id")     Long       id,
            @Param("active") Boolean    active,
            @Param("status") UserStatus status
    );

    // -------------------------------------------------------------------------
    // Password reset
    // -------------------------------------------------------------------------

    @Modifying
    @Query("""
        UPDATE User u
        SET u.resetToken = :token, u.resetTokenExpiry = :expiry
        WHERE u.id = :id
    """)
    void setResetToken(
            @Param("id")     Long          id,
            @Param("token")  String        token,
            @Param("expiry") LocalDateTime expiry
    );

    @Modifying
    @Query("""
        UPDATE User u
        SET u.passwordHash = :hash, u.resetToken = NULL, u.resetTokenExpiry = NULL
        WHERE u.id = :id
    """)
    void updatePassword(@Param("id") Long id, @Param("hash") String hash);

    // -------------------------------------------------------------------------
    // Gamification
    // -------------------------------------------------------------------------

    @Modifying
    @Query("""
        UPDATE User u
        SET u.xp = u.xp + :amount,
            u.level = :level,
            u.nextLevelXp = :nextLevelXp
        WHERE u.id = :id
    """)
    void addXpAndUpdateLevel(
            @Param("id")         Long    id,
            @Param("amount")     Integer amount,
            @Param("level")      Integer level,
            @Param("nextLevelXp") Integer nextLevelXp
    );

    @Modifying
    @Query("UPDATE User u SET u.performanceScore = :score WHERE u.id = :id")
    void updatePerformanceScore(@Param("id") Long id, @Param("score") java.math.BigDecimal score);
}