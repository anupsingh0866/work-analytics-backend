package com.workanalytics.backend.dto.worklog;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * All WorkLog-related DTOs.
 * Covers: GET /work-logs, POST /work-logs,
 *         PUT /work-logs/{id}, DELETE /work-logs/{id},
 *         GET /work-logs/summary
 */
public class WorkLogDtos {

    // -------------------------------------------------------------------------
    // Full Work Log Response  —  GET /work-logs
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class WorkLogResponse {
        private Long id;

        // User
        private Long userId;
        private String userName;
        private String userAvatar;

        // Task
        private Long taskId;
        private String taskTitle;

        // Project
        private Long projectId;
        private String projectName;

        private BigDecimal hours;
        private String description;
        private LocalDate logDate;

        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    // -------------------------------------------------------------------------
    // POST /work-logs  —  Create Work Log
    // project_id is resolved from the task at service layer (not required here)
    // -------------------------------------------------------------------------

    @Data
    public static class CreateWorkLogRequest {

        @NotNull(message = "Task ID is required")
        private Long taskId;

        @NotNull(message = "Hours is required")
        @DecimalMin(value = "0.1", message = "Hours must be greater than 0")
        @DecimalMax(value = "24.0", message = "Cannot log more than 24 hours per entry")
        private BigDecimal hours;

        private String description;

        @NotNull(message = "Log date is required")
        private LocalDate logDate;
    }

    // -------------------------------------------------------------------------
    // PUT /work-logs/{id}  —  Update Work Log
    // -------------------------------------------------------------------------

    @Data
    public static class UpdateWorkLogRequest {

        @DecimalMin(value = "0.1", message = "Hours must be greater than 0")
        @DecimalMax(value = "24.0", message = "Cannot log more than 24 hours per entry")
        private BigDecimal hours;

        private String description;

        private LocalDate logDate;
    }

    // -------------------------------------------------------------------------
    // GET /work-logs/summary  —  User work summary
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WorkLogSummaryResponse {
        private Long userId;
        private String userName;
        private BigDecimal totalHours;
        private BigDecimal thisWeekHours;
        private BigDecimal thisMonthHours;
        private Integer totalLogsCount;

        // Per-project breakdown
        private java.util.List<ProjectHourBreakdown> projectBreakdown;

        @Data
        @Builder
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ProjectHourBreakdown {
            private Long projectId;
            private String projectName;
            private BigDecimal hours;
        }
    }
}
