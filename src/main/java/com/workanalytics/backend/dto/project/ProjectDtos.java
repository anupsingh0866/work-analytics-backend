package com.workanalytics.backend.dto.project;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.ProjectMemberRole;
import com.workanalytics.backend.enums.ProjectStatus;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * All Project-related DTOs.
 * Covers: GET /projects, GET /projects/{id}, POST /projects,
 *         PUT /projects/{id}, DELETE /projects/{id},
 *         PATCH /projects/{id}/status,
 *         POST /projects/{id}/members, DELETE /projects/{id}/members/{userId},
 *         GET /projects/{id}/statistics
 */
public class ProjectDtos {

    // -------------------------------------------------------------------------
    // Full Project Response  —  GET /projects, GET /projects/{id}
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class ProjectResponse {
        private Long id;
        private String name;
        private String description;
        private ProjectStatus status;
        private PriorityLevel priority;
        private Boolean isArchived;

        // Manager info
        private Long managerId;
        private String managerName;
        private String managerAvatar;

        // Timeline
        private LocalDate startDate;
        private LocalDate endDate;
        private LocalDate actualStartDate;
        private LocalDate actualEndDate;

        // Progress (maintained by DB trigger)
        private BigDecimal progress;
        private Integer taskCount;
        private Integer completedTaskCount;

        // Budget (Phase 2)
        private BigDecimal budget;
        private BigDecimal spentAmount;

        // Cosmetics
        private String color;
        private String icon;

        // Team members (summary list)
        private List<ProjectMemberResponse> teamMembers;

        // Task counts for project card
        private Long pendingTasks;
        private Long inProgressTasks;

        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // -------------------------------------------------------------------------
    // Project Member Response  —  nested in ProjectResponse
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectMemberResponse {
        private Long userId;
        private String name;
        private String avatar;
        private String email;
        private ProjectMemberRole role;
        private LocalDateTime joinedAt;
    }

    // -------------------------------------------------------------------------
    // POST /projects  —  Create Project (Manager only)
    // -------------------------------------------------------------------------

    @Data
    public static class CreateProjectRequest {

        @NotBlank(message = "Project name is required")
        @Size(max = 255)
        private String name;

        private String description;

        private ProjectStatus status = ProjectStatus.TO_DO;

        private PriorityLevel priority = PriorityLevel.MEDIUM;

        private LocalDate startDate;

        @NotNull(message = "End date is required")
        private LocalDate endDate;

        private BigDecimal budget;

        @Size(max = 7, message = "Color must be a valid hex code")
        private String color = "#9b87f5";

        private String icon;

        // User IDs to add as MEMBER on creation
        private List<Long> teamMemberIds;
    }

    // -------------------------------------------------------------------------
    // PUT /projects/{id}  —  Update Project
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateProjectRequest {

        @Size(max = 255)
        private String name;

        private String description;

        private PriorityLevel priority;

        private LocalDate startDate;
        private LocalDate endDate;
        private LocalDate actualStartDate;
        private LocalDate actualEndDate;

        private BigDecimal budget;

        @Size(max = 7)
        private String color;

        private String icon;

        private Boolean isArchived;
    }

    // -------------------------------------------------------------------------
    // PATCH /projects/{id}/status
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateProjectStatusRequest {
        @NotNull(message = "Status is required")
        private ProjectStatus status;
    }

    // -------------------------------------------------------------------------
    // POST /projects/{id}/members  —  Add team members
    // -------------------------------------------------------------------------

    @Data
    public static class AddMembersRequest {
        @NotEmpty(message = "At least one user ID is required")
        private List<Long> userIds;

        // Optional role for new members — defaults to MEMBER
        private ProjectMemberRole role = ProjectMemberRole.MEMBER;
    }

    // -------------------------------------------------------------------------
    // GET /projects/{id}/statistics
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectStatsResponse {
        private Long projectId;
        private String projectName;
        private BigDecimal progress;
        private Integer totalTasks;
        private Long completedTasks;
        private Long inProgressTasks;
        private Long pendingTasks;
        private Long totalMembers;
        private BigDecimal totalLoggedHours;
        private BigDecimal budget;
        private BigDecimal spentAmount;

        // Task type breakdown
        private Long bugCount;
        private Long featureCount;
        private Long storyCount;

        // Priority breakdown
        private Long criticalTasks;
        private Long highTasks;
        private Long mediumTasks;
        private Long lowTasks;
    }
}
