//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.UserRole;
//import com.workanalytics.backend.enums.UserStatus;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//
///**
// * Maps to: users table (V1 migration)
// * Core user entity — identity, role, gamification, soft-delete.
// */
//@Entity
//@Table(name = "users")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class User {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    // -------------------------------------------------------------------------
//    // Identity
//    // -------------------------------------------------------------------------
//
//    @Column(name = "name", nullable = false, length = 255)
//    private String name;
//
//    @Column(name = "email", nullable = false, unique = true, length = 255)
//    private String email;
//
//    @Column(name = "password_hash", nullable = false, length = 255)
//    private String passwordHash;
//
//    @Column(name = "phone", length = 20)
//    private String phone;
//
//    @Column(name = "avatar", columnDefinition = "TEXT")
//    private String avatar;
//
//    // -------------------------------------------------------------------------
//    // Role & Permissions
//    // -------------------------------------------------------------------------
//
//    @Enumerated(EnumType.STRING)
//    @Column(name = "role", nullable = false, columnDefinition = "user_role")
//    private UserRole role;
//
//    @Builder.Default
//    @Column(name = "can_manage_users", nullable = false)
//    private Boolean canManageUsers = false;
//
//    // -------------------------------------------------------------------------
//    // Profile
//    // -------------------------------------------------------------------------
//
//    @Column(name = "department", length = 100)
//    private String department;
//
//    @Column(name = "designation", length = 100)
//    private String designation;
//
//    @Column(name = "location", length = 255)
//    private String location;
//
//    @Column(name = "bio", columnDefinition = "TEXT")
//    private String bio;
//
//    @Column(name = "joining_date", nullable = false)
//    private LocalDate joiningDate;
//
//    // -------------------------------------------------------------------------
//    // Account State
//    // -------------------------------------------------------------------------
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    @Column(name = "status", nullable = false, columnDefinition = "user_status")
//    private UserStatus status = UserStatus.ACTIVE;
//    @Builder.Default
//    @Column(name = "is_active", nullable = false)
//    private Boolean isActive = true;
//
//    @Column(name = "last_active")
//    private LocalDateTime lastActive;
//    @Builder.Default
//    @Column(name = "email_verified", nullable = false)
//    private Boolean emailVerified = false;
//
//    // -------------------------------------------------------------------------
//    // Password Reset
//    // -------------------------------------------------------------------------
//
//    @Column(name = "reset_token", length = 255)
//    private String resetToken;
//
//    @Column(name = "reset_token_expiry")
//    private LocalDateTime resetTokenExpiry;
//
//    // -------------------------------------------------------------------------
//    // Gamification
//    // -------------------------------------------------------------------------
//    @Builder.Default
//    @Column(name = "level", nullable = false)
//    private Integer level = 1;
//    @Builder.Default
//    @Column(name = "xp", nullable = false)
//    private Integer xp = 0;
//    @Builder.Default
//    @Column(name = "next_level_xp", nullable = false)
//    private Integer nextLevelXp = 100;
//    @Builder.Default
//    @Column(name = "performance_score", nullable = false, precision = 5, scale = 2)
//    private BigDecimal performanceScore = BigDecimal.ZERO;
//
//    // -------------------------------------------------------------------------
//    // Audit
//    // -------------------------------------------------------------------------
//
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//
//    @UpdateTimestamp
//    @Column(name = "updated_at", nullable = false)
//    private LocalDateTime updatedAt;
//
//    @Column(name = "deleted_at")
//    private LocalDateTime deletedAt;
//
//    // -------------------------------------------------------------------------
//    // Helpers
//    // -------------------------------------------------------------------------
//
//    public boolean isDeleted() {
//        return this.deletedAt != null;
//    }
//
//    public boolean isAdmin() {
//        return UserRole.ADMIN.equals(this.role);
//    }
//
//    public boolean isManager() {
//        return UserRole.MANAGER.equals(this.role);
//    }
//
//    public boolean isEmployee() {
//        return UserRole.EMPLOYEE.equals(this.role);
//    }
//}

package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Maps to: users table (V1 migration)
 * Core user entity — identity, role, gamification, soft-delete.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // -------------------------------------------------------------------------
    // Identity
    // -------------------------------------------------------------------------

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "avatar", columnDefinition = "TEXT")
    private String avatar;

    // -------------------------------------------------------------------------
    // Role & Permissions
    // -------------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private UserRole role;

    @Column(name = "can_manage_users", nullable = false)
    private Boolean canManageUsers = false;

    // -------------------------------------------------------------------------
    // Profile
    // -------------------------------------------------------------------------

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "location", length = 255)
    private String location;

    @Column(name = "bio", columnDefinition = "TEXT")
    private String bio;

    @Column(name = "joining_date", nullable = false)
    private LocalDate joiningDate;

    // -------------------------------------------------------------------------
    // Account State
    // -------------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private UserStatus status = UserStatus.ACTIVE;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "last_active")
    private LocalDateTime lastActive;

    @Column(name = "email_verified", nullable = false)
    private Boolean emailVerified = false;

    // -------------------------------------------------------------------------
    // Password Reset
    // -------------------------------------------------------------------------

    @Column(name = "reset_token", length = 255)
    private String resetToken;

    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;

    // -------------------------------------------------------------------------
    // Gamification
    // -------------------------------------------------------------------------

    @Column(name = "level", nullable = false)
    private Integer level = 1;

    @Column(name = "xp", nullable = false)
    private Integer xp = 0;

    @Column(name = "next_level_xp", nullable = false)
    private Integer nextLevelXp = 100;

    @Column(name = "performance_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal performanceScore = BigDecimal.ZERO;

    // -------------------------------------------------------------------------
    // Audit
    // -------------------------------------------------------------------------

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    public boolean isAdmin() {
        return UserRole.ADMIN.equals(this.role);
    }

    public boolean isManager() {
        return UserRole.MANAGER.equals(this.role);
    }

    public boolean isEmployee() {
        return UserRole.EMPLOYEE.equals(this.role);
    }
}