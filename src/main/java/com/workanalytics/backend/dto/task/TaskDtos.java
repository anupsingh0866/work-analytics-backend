//package com.workanalytics.backend.dto.task;
//
//import com.fasterxml.jackson.annotation.JsonInclude;
//import com.workanalytics.backend.enums.PriorityLevel;
//import com.workanalytics.backend.enums.TaskStatus;
//import com.workanalytics.backend.enums.TaskType;
//import jakarta.validation.constraints.*;
//import lombok.*;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//
///**
// * All Task-related DTOs.
// * Covers: GET /tasks, GET /tasks/{id}, POST /tasks, PUT /tasks/{id},
// *         DELETE /tasks/{id}, PATCH status/progress/assign,
// *         POST|GET /tasks/{id}/comments,
// *         POST|DELETE /tasks/{id}/attachments/{id},
// *         POST /tasks/{id}/subtasks, PUT /tasks/{id}/subtasks/{id},
// *         POST|DELETE /tasks/{id}/watchers
// */
//public class TaskDtos {
//
//    // -------------------------------------------------------------------------
//    // Assignee/Reporter summary — reused across task responses
//    // -------------------------------------------------------------------------
//
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class UserRef {
//        private Long id;
//        private String name;
//        private String avatar;
//    }
//
//    // -------------------------------------------------------------------------
//    // Full Task Response  —  GET /tasks, GET /tasks/{id}
//    // -------------------------------------------------------------------------
//
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    @JsonInclude(JsonInclude.Include.NON_NULL)
//    public static class TaskResponse {
//        private Long id;
//        private String title;
//        private String description;
//        private TaskType type;
//        private TaskStatus status;
//        private PriorityLevel priority;
//
//        // Project
//        private Long projectId;
//        private String projectName;
//
//        // Hierarchy
//        private Long parentTaskId;
//        private List<SubtaskResponse> subtasks;
//
//        // People
//        private UserRef assignedTo;
//        private UserRef assignedBy;
//
//        // Time & effort
//        private BigDecimal estimatedHours;
//        private BigDecimal loggedHours;
//        private BigDecimal progress;
//
//        // Timeline
//        private LocalDate startDate;
//        private LocalDate dueDate;
//        private LocalDateTime completedDate;
//
//        // Agile (Phase 2)
//        private Integer storyPoints;
//        private Integer sprintId;
//
//        // Blocking
//        private Boolean isBlocked;
//        private String blockedReason;
//
//        // Tags
//        private List<String> tags;
//
//        // Counts (for task card / list)
//        private Integer commentCount;
//        private Integer attachmentCount;
//        private List<Long> watcherIds;
//
//        // Attachments (full detail on task detail screen)
//        private List<AttachmentResponse> attachments;
//
//        // Ordering
//        private Integer orderIndex;
//
//        private LocalDateTime createdAt;
//        private LocalDateTime updatedAt;
//    }
//
//    // -------------------------------------------------------------------------
//    // Subtask Response  —  nested in TaskResponse
//    // -------------------------------------------------------------------------
//
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class SubtaskResponse {
//        private Long id;
//        private String title;
//        private TaskStatus status;
//        private PriorityLevel priority;
//        private BigDecimal progress;
//        private UserRef assignedTo;
//        private LocalDate dueDate;
//    }
//
//    // -------------------------------------------------------------------------
//    // POST /tasks  —  Create Task
//    // Manager: can assign to anyone in the project
//    // Employee: can only assign to self (enforced at service layer)
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class CreateTaskRequest {
//
//        @NotBlank(message = "Title is required")
//        @Size(max = 500)
//        private String title;
//
//        private String description;
//
//        private TaskType type = TaskType.TASK;
//
//        private TaskStatus status = TaskStatus.TO_DO;
//
//        @NotNull(message = "Priority is required")
//        private PriorityLevel priority;
//
//        @NotNull(message = "Project ID is required")
//        private Long projectId;
//
//        private Long parentTaskId;          // null = top-level task
//
//        private Long assignedTo;            // null = unassigned
//
//        @DecimalMin(value = "0.0", message = "Estimated hours must be positive")
//        private BigDecimal estimatedHours;
//
//        private LocalDate startDate;
//        private LocalDate dueDate;
//
//        private Integer storyPoints;
//
//        @DecimalMin(value = "0.0")
//        @DecimalMax(value = "100.0")
//        private BigDecimal progress = BigDecimal.ZERO;
//
//        private List<String> tags;          // tag names — created if not exist
//    }
//
//    // -------------------------------------------------------------------------
//    // PUT /tasks/{id}  —  Update Task
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class UpdateTaskRequest {
//
//        @Size(max = 500)
//        private String title;
//
//        private String description;
//
//        private TaskType type;
//        private TaskStatus status;
//        private PriorityLevel priority;
//
//        private Long assignedTo;
//
//        @DecimalMin(value = "0.0")
//        private BigDecimal estimatedHours;
//
//        private LocalDate startDate;
//        private LocalDate dueDate;
//
//        @DecimalMin(value = "0.0")
//        @DecimalMax(value = "100.0")
//        private BigDecimal progress;
//
//        private Integer storyPoints;
//
//        private Boolean isBlocked;
//        private String blockedReason;
//
//        private List<String> tags;
//
//        private Integer orderIndex;
//    }
//
//    // -------------------------------------------------------------------------
//    // PATCH /tasks/{id}/status
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class UpdateTaskStatusRequest {
//        @NotNull(message = "Status is required")
//        private TaskStatus status;
//    }
//
//    // -------------------------------------------------------------------------
//    // PATCH /tasks/{id}/progress
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class UpdateTaskProgressRequest {
//        @NotNull(message = "Progress is required")
//        @DecimalMin(value = "0.0", message = "Progress cannot be negative")
//        @DecimalMax(value = "100.0", message = "Progress cannot exceed 100")
//        private BigDecimal progress;
//    }
//
//    // -------------------------------------------------------------------------
//    // PATCH /tasks/{id}/assign  (Manager only)
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class AssignTaskRequest {
//        @NotNull(message = "assignedTo user ID is required")
//        private Long assignedTo;
//    }
//
//    // -------------------------------------------------------------------------
//    // POST /tasks/{id}/subtasks
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class CreateSubtaskRequest {
//
//        @NotBlank(message = "Title is required")
//        @Size(max = 500)
//        private String title;
//
//        private String description;
//
//        private PriorityLevel priority = PriorityLevel.MEDIUM;
//
//        private Long assignedTo;
//
//        @DecimalMin(value = "0.0")
//        private BigDecimal estimatedHours;
//
//        private LocalDate dueDate;
//    }
//
//    // -------------------------------------------------------------------------
//    // POST /tasks/{id}/comments  —  Add Comment
//    // -------------------------------------------------------------------------
//
//    @Data
//    public static class CreateCommentRequest {
//
//        @NotBlank(message = "Comment text is required")
//        private String comment;
//
//        private Long parentCommentId;       // null = top-level comment
//
//        // User IDs mentioned via @username
//        private List<Integer> mentions;
//    }
//
//    // -------------------------------------------------------------------------
//    // Comment Response  —  GET /tasks/{id}/comments
//    // -------------------------------------------------------------------------
//
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    @JsonInclude(JsonInclude.Include.NON_NULL)
//    public static class CommentResponse {
//        private Long id;
//        private Long taskId;
//        private UserRef user;
//        private Long parentCommentId;
//        private String comment;
//        private List<Integer> mentions;
//        private Boolean isEdited;
//        private List<CommentResponse> replies;
//        private LocalDateTime createdAt;
//        private LocalDateTime updatedAt;
//        private Boolean deleted;            // true if soft-deleted — show placeholder
//    }
//
//    // -------------------------------------------------------------------------
//    // Attachment Response  —  nested in TaskResponse + list endpoint
//    // -------------------------------------------------------------------------
//
//    @Data
//    @Builder
//    @NoArgsConstructor
//    @AllArgsConstructor
//    public static class AttachmentResponse {
//        private Long id;
//        private Long taskId;
//        private UserRef uploadedBy;
//        private String fileName;
//        private String fileUrl;
//        private Long fileSize;
//        private String fileType;
//        private LocalDateTime createdAt;
//    }
//}
package com.workanalytics.backend.dto.task;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.enums.TaskType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * All Task-related DTOs.
 * Covers: GET /tasks, GET /tasks/{id}, POST /tasks, PUT /tasks/{id},
 *         DELETE /tasks/{id}, PATCH status/progress/assign,
 *         POST|GET /tasks/{id}/comments,
 *         POST|DELETE /tasks/{id}/attachments/{id},
 *         POST /tasks/{id}/subtasks, PUT /tasks/{id}/subtasks/{id},
 *         POST|DELETE /tasks/{id}/watchers
 */
public class TaskDtos {

    // -------------------------------------------------------------------------
    // Assignee/Reporter summary — reused across task responses
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserRef {
        private Long id;
        private String name;
        private String avatar;
    }

    // -------------------------------------------------------------------------
    // Full Task Response  —  GET /tasks, GET /tasks/{id}
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class TaskResponse {
        private Long id;
        private String title;
        private String description;
        private TaskType type;
        private TaskStatus status;
        private PriorityLevel priority;

        // Project
        private Long projectId;
        private String projectName;

        // Hierarchy
        private Long parentTaskId;
        private List<SubtaskResponse> subtasks;

        // People
        private UserRef assignedTo;
        private UserRef assignedBy;

        // Time & effort
        private BigDecimal estimatedHours;
        private BigDecimal loggedHours;
        private BigDecimal progress;

        // Timeline
        private LocalDate startDate;
        private LocalDate dueDate;
        private LocalDateTime completedDate;

        // Agile (Phase 2)
        private Integer storyPoints;
        private Integer sprintId;

        // Blocking
        private Boolean isBlocked;
        private String blockedReason;

        // Tags
        private List<String> tags;

        // Counts (for task card / list)
        private Integer commentCount;
        private Integer attachmentCount;
        private List<Long> watcherIds;

        // Attachments (full detail on task detail screen)
        private List<AttachmentResponse> attachments;

        // Ordering
        private Integer orderIndex;

        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // -------------------------------------------------------------------------
    // Subtask Response  —  nested in TaskResponse
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SubtaskResponse {
        private Long id;
        private String title;
        private TaskStatus status;
        private PriorityLevel priority;
        private BigDecimal progress;
        private UserRef assignedTo;
        private LocalDate dueDate;
    }

    // -------------------------------------------------------------------------
    // POST /tasks  —  Create Task
    // Manager: can assign to anyone in the project
    // Employee: can only assign to self (enforced at service layer)
    // -------------------------------------------------------------------------

    @Data
    public static class CreateTaskRequest {

        @NotBlank(message = "Title is required")
        @Size(max = 500)
        private String title;

        private String description;

        private TaskType type = TaskType.TASK;

        private TaskStatus status = TaskStatus.TO_DO;

        @NotNull(message = "Priority is required")
        private PriorityLevel priority;

        @NotNull(message = "Project ID is required")
        private Long projectId;

        private Long parentTaskId;          // null = top-level task

        private Long assignedTo;            // null = unassigned

        @DecimalMin(value = "0.0", message = "Estimated hours must be positive")
        private BigDecimal estimatedHours;

        private LocalDate startDate;
        private LocalDate dueDate;

        private Integer storyPoints;

        @DecimalMin(value = "0.0")
        @DecimalMax(value = "100.0")
        private BigDecimal progress = BigDecimal.ZERO;

        private List<String> tags;          // tag names — created if not exist
    }

    // -------------------------------------------------------------------------
    // PUT /tasks/{id}  —  Update Task
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateTaskRequest {

        @Size(max = 500)
        private String title;

        private String description;

        private TaskType type;
        private TaskStatus status;
        private PriorityLevel priority;

        private Long assignedTo;

        @DecimalMin(value = "0.0")
        private BigDecimal estimatedHours;

        private LocalDate startDate;
        private LocalDate dueDate;

        @DecimalMin(value = "0.0")
        @DecimalMax(value = "100.0")
        private BigDecimal progress;

        private Integer storyPoints;

        private Boolean isBlocked;
        private String blockedReason;

        private List<String> tags;

        private Integer orderIndex;
    }

    // -------------------------------------------------------------------------
    // PATCH /tasks/{id}/status
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateTaskStatusRequest {
        @NotNull(message = "Status is required")
        private TaskStatus status;
    }

    // -------------------------------------------------------------------------
    // PATCH /tasks/{id}/progress
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateTaskProgressRequest {
        @NotNull(message = "Progress is required")
        @DecimalMin(value = "0.0", message = "Progress cannot be negative")
        @DecimalMax(value = "100.0", message = "Progress cannot exceed 100")
        private BigDecimal progress;
    }

    // -------------------------------------------------------------------------
    // PATCH /tasks/{id}/assign  (Manager only)
    // -------------------------------------------------------------------------

    @Data
    public static class AssignTaskRequest {
        @NotNull(message = "assignedTo user ID is required")
        private Long assignedTo;
    }

    // -------------------------------------------------------------------------
    // POST /tasks/{id}/subtasks
    // -------------------------------------------------------------------------

    @Data
    public static class CreateSubtaskRequest {

        @NotBlank(message = "Title is required")
        @Size(max = 500)
        private String title;

        private String description;

        private PriorityLevel priority = PriorityLevel.MEDIUM;

        private Long assignedTo;

        @DecimalMin(value = "0.0")
        private BigDecimal estimatedHours;

        private LocalDate dueDate;
    }

    // -------------------------------------------------------------------------
    // POST /tasks/{id}/comments  —  Add Comment
    // -------------------------------------------------------------------------

    @Data
    public static class CreateCommentRequest {

        @NotBlank(message = "Comment text is required")
        private String comment;

        private Long parentCommentId;       // null = top-level comment

        // User IDs to mention — resolved to full UserRef in response
        private List<Long> mentionUserIds;
    }

    // -------------------------------------------------------------------------
    // Comment Response  —  GET /tasks/{id}/comments
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class CommentResponse {
        private Long id;
        private Long taskId;
        private UserRef user;               // who wrote the comment
        private Long parentCommentId;
        private String comment;
        private List<UserRef> mentions;     // full user objects — id + name + avatar
        private Boolean isEdited;
        private List<CommentResponse> replies;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private Boolean deleted;            // true if soft-deleted — show placeholder
    }

    // -------------------------------------------------------------------------
    // Attachment Response  —  nested in TaskResponse + list endpoint
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AttachmentResponse {
        private Long id;
        private Long taskId;
        private UserRef uploadedBy;
        private String fileName;
        private String fileUrl;
        private Long fileSize;
        private String fileType;
        private LocalDateTime createdAt;
    }
}