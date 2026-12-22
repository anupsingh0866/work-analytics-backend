package com.workanalytics.backend.dto.user;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.math.BigDecimal;

/**
 * All User-related DTOs.
 * Covers: GET /users, GET /users/{id}, POST /users, PUT /users/{id},
 *         PATCH /users/{id}/status, PATCH /users/{id}/role
 *         + User Management screen (pending user approval/rejection)
 */
public class UserDtos {

    // -------------------------------------------------------------------------
    // Full User Response  —  GET /users, GET /users/{id}
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class UserResponse {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private String avatar;
        private UserRole role;
        private Boolean canManageUsers;
        private String department;
        private String designation;
        private String location;
        private String bio;
        private UserStatus status;
        private Boolean isActive;
        private LocalDate joiningDate;
        private LocalDateTime lastActive;
        private Integer level;
        private Integer xp;
        private Integer nextLevelXp;
        private BigDecimal performanceScore;
        private Long tasksCompleted;        // computed from tasks table
        private Long activeTasks;           // computed from tasks table
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // -------------------------------------------------------------------------
    // Compact User Summary  —  used in dropdowns, task assignee, team lists
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserSummaryResponse {
        private Long id;
        private String name;
        private String email;
        private String avatar;
        private UserRole role;
        private String department;
        private String designation;
        private BigDecimal performanceScore;
    }

    // -------------------------------------------------------------------------
    // POST /users  —  Create User (Manager/Admin with canManageUsers=true)
    // -------------------------------------------------------------------------

    @Data
    public static class CreateUserRequest {

        @NotBlank(message = "Name is required")
        @Size(max = 255)
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Invalid email format")
        private String email;

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be at least 8 characters")
        private String password;

        private UserRole role = UserRole.EMPLOYEE;

        @Size(max = 20)
        private String phone;

        @Size(max = 100)
        private String department;

        @Size(max = 100)
        private String designation;

        @Size(max = 255)
        private String location;

        private Boolean canManageUsers = false;
    }

    // -------------------------------------------------------------------------
    // PUT /users/{id}  —  Update User
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateUserRequest {

        @Size(max = 255)
        private String name;

        @Size(max = 20)
        private String phone;

        @Size(max = 100)
        private String department;

        @Size(max = 100)
        private String designation;

        @Size(max = 255)
        private String location;

        private Boolean canManageUsers;
        private Boolean isActive;
    }

    // -------------------------------------------------------------------------
    // PATCH /users/{id}/status  —  Toggle Active/Inactive
    // -------------------------------------------------------------------------

    @Data
    public static class ToggleStatusRequest {
        @NotNull(message = "isActive is required")
        private Boolean isActive;
    }

    // -------------------------------------------------------------------------
    // PATCH /users/{id}/role  —  Update Role
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateRoleRequest {
        @NotNull(message = "Role is required")
        private UserRole role;

        private Boolean canManageUsers = false;
    }

    // -------------------------------------------------------------------------
    // Pending User Response  —  User Management "Approve New Users" section
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PendingUserResponse {
        private Long id;
        private String name;
        private String email;
        private String phone;
        private UserRole requestedRole;
        private String department;
        private String designation;
        private LocalDateTime requestDate;
    }

    // -------------------------------------------------------------------------
    // POST approve pending user  —  assign role and activate
    // -------------------------------------------------------------------------

    @Data
    public static class ApprovePendingUserRequest {
        @NotNull(message = "Role is required")
        private UserRole role;

        private Boolean canManageUsers = false;
    }
}
