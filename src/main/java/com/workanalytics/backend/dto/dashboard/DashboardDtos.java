package com.workanalytics.backend.dto.dashboard;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.TaskStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

/**
 * All Dashboard & Analytics DTOs.
 * Covers: GET /dashboard/statistics,
 *         GET /dashboard/team-performance,
 *         GET /dashboard/project-analytics,
 *         GET /dashboard/user-analytics
 *         GET /team, GET /team/performance, GET /team/workload
 */
public class DashboardDtos {

    // -------------------------------------------------------------------------
    // GET /dashboard/statistics  —  main dashboard screen
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DashboardStatsResponse {

        private OverviewStats overview;
        private List<DailyProgress> weeklyProgress;     // Mon–Sun
        private List<HourlyProductivity> productivityData;
        private TaskDistribution taskDistribution;
        private PriorityBreakdown priorityBreakdown;
        private List<RecentTask> recentTasks;
        private List<TeamActivityItem> teamActivity;

        // ── Nested types ──

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class OverviewStats {
            private Long totalTasks;
            private Long completedTasks;
            private Long pendingTasks;
            private Long inProgressTasks;
            private BigDecimal teamPerformance;     // avg across team (manager view)
            private BigDecimal myPerformance;       // current user's score
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class DailyProgress {
            private String day;             // "Mon", "Tue" …
            private Long tasks;
            private Long completed;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class HourlyProductivity {
            private String hour;            // "9AM", "10AM" …
            private Integer productivity;   // 0–100
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class TaskDistribution {
            private Long completed;
            private Long inProgress;
            private Long pending;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class PriorityBreakdown {
            private Long critical;
            private Long high;
            private Long medium;
            private Long low;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class RecentTask {
            private Long id;
            private String title;
            private PriorityLevel priority;
            private TaskStatus status;
            private BigDecimal progress;
            private LocalDate dueDate;
            private String assignee;
            private String assigneeAvatar;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class TeamActivityItem {
            private Long userId;
            private String userName;
            private String userAvatar;
            private String action;          // "completed", "started", "commented on"
            private String taskTitle;
            private String timeAgo;         // "5m ago", "2h ago"
        }
    }

    // -------------------------------------------------------------------------
    // GET /dashboard/team-performance  +  GET /team/performance
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TeamPerformanceResponse {

        private BigDecimal averagePerformance;
        private List<MemberPerformance> members;
        private List<WeeklyTrend> weeklyTrends;
        private List<MemberPerformance> topPerformers;  // top 3

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class MemberPerformance {
            private Long userId;
            private String name;
            private String avatar;
            private String designation;
            private BigDecimal performanceScore;
            private Long tasksCompleted;
            private Long totalTasks;
            private Integer level;
            private Integer xp;
            // Achievement badge icons for profile/team card
            private List<String> badgeIcons;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class WeeklyTrend {
            private String week;            // "Week 1", "Week 2" …
            private BigDecimal teamAvg;
            private BigDecimal myScore;
        }
    }

    // -------------------------------------------------------------------------
    // GET /dashboard/project-analytics?projectId={id}
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProjectAnalyticsResponse {
        private Long projectId;
        private String projectName;
        private BigDecimal progress;
        private Long totalTasks;
        private Long completedTasks;
        private Long overdueTasks;
        private BigDecimal totalLoggedHours;
        private List<MemberContribution> memberContributions;
        private Map<String, Long> statusBreakdown;      // status → count
        private Map<String, Long> typeBreakdown;        // type → count
        private List<DailyBurndown> burndown;

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class MemberContribution {
            private Long userId;
            private String name;
            private String avatar;
            private Long tasksCompleted;
            private BigDecimal hoursLogged;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class DailyBurndown {
            private LocalDate date;
            private Long remainingTasks;
            private Long completedTasks;
        }
    }

    // -------------------------------------------------------------------------
    // GET /dashboard/user-analytics?userId={id}&period={WEEK|MONTH|YEAR}
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserAnalyticsResponse {
        private Long userId;
        private String userName;
        private BigDecimal performanceScore;
        private Long totalTasksAssigned;
        private Long totalTasksCompleted;
        private BigDecimal completionRate;          // %
        private BigDecimal totalHoursLogged;
        private List<PerformancePoint> performanceHistory;  // for area chart
        private List<ProjectHours> projectHoursBreakdown;

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class PerformancePoint {
            private String period;              // e.g. "Jan", "Feb", "Week 1"
            private BigDecimal score;
            private Long tasksCompleted;
        }

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class ProjectHours {
            private Long projectId;
            private String projectName;
            private BigDecimal hours;
        }
    }

    // -------------------------------------------------------------------------
    // GET /team/workload?userId={id}
    // -------------------------------------------------------------------------

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserWorkloadResponse {
        private Long userId;
        private String userName;
        private Long totalActiveTasks;
        private Long overdueTasksCount;
        private BigDecimal totalEstimatedHours;
        private BigDecimal totalLoggedHours;
        private List<WorkloadTask> tasks;

        @Data @Builder @NoArgsConstructor @AllArgsConstructor
        public static class WorkloadTask {
            private Long taskId;
            private String title;
            private TaskStatus status;
            private PriorityLevel priority;
            private BigDecimal progress;
            private LocalDate dueDate;
            private Boolean isOverdue;
        }
    }
}