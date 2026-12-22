package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.dashboard.DashboardDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.exception.ResourceNotFoundException;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final TaskRepository            taskRepository;
    private final ProjectRepository         projectRepository;
    private final ProjectMemberRepository   projectMemberRepository;
    private final UserRepository            userRepository;
    private final WorkLogRepository         workLogRepository;
    private final ActivityLogRepository     activityLogRepository;
    private final PerformanceHistoryRepository performanceHistoryRepository;

    // ── Main dashboard stats ──────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardDtos.DashboardStatsResponse getStatistics(Long callerId, boolean isManager) {

        long total      = taskRepository.countTotalByUser(callerId);
        long completed  = taskRepository.countCompletedByUser(callerId);
        long inProgress = taskRepository.countInProgressByUser(callerId);
        long pending    = taskRepository.countPendingByUser(callerId);

        User user = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();

        // Team performance — avg of all team members' performance scores (manager only)
        BigDecimal teamPerformance = BigDecimal.ZERO;
        if (isManager) {
            List<User> teamMembers = userRepository.findByProjectId(callerId); // gets all members
            if (!teamMembers.isEmpty()) {
                teamPerformance = teamMembers.stream()
                        .map(User::getPerformanceScore)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(teamMembers.size()), 2, RoundingMode.HALF_UP);
            }
        }

        // Weekly progress (Mon–Sun current week)
        List<DashboardDtos.DashboardStatsResponse.DailyProgress> weeklyProgress =
                buildWeeklyProgress(callerId);

        // Priority breakdown
        Map<String, Long> priorityMap = new HashMap<>();
        taskRepository.countActivePriorityBreakdownByUser(callerId)
                .forEach(row -> priorityMap.put(row[0].toString(), (Long) row[1]));

        DashboardDtos.DashboardStatsResponse.PriorityBreakdown priorityBreakdown =
                DashboardDtos.DashboardStatsResponse.PriorityBreakdown.builder()
                        .critical(priorityMap.getOrDefault("CRITICAL", 0L))
                        .high(priorityMap.getOrDefault("HIGH", 0L))
                        .medium(priorityMap.getOrDefault("MEDIUM", 0L))
                        .low(priorityMap.getOrDefault("LOW", 0L))
                        .build();

        // Recent tasks (last 5)
        List<DashboardDtos.DashboardStatsResponse.RecentTask> recentTasks =
                taskRepository.findRecentByAssignedUser(callerId, PageRequest.of(0, 5))
                        .stream()
                        .map(t -> DashboardDtos.DashboardStatsResponse.RecentTask.builder()
                                .id(t.getId())
                                .title(t.getTitle())
                                .priority(t.getPriority())
                                .status(t.getStatus())
                                .progress(t.getProgress())
                                .dueDate(t.getDueDate())
                                .assignee(t.getAssignedTo() != null ? t.getAssignedTo().getName() : null)
                                .assigneeAvatar(t.getAssignedTo() != null ? t.getAssignedTo().getAvatar() : null)
                                .build())
                        .toList();

        // Team activity (last 6 actions)
        List<DashboardDtos.DashboardStatsResponse.TeamActivityItem> teamActivity =
                isManager ? buildTeamActivity(callerId) : List.of();

        return DashboardDtos.DashboardStatsResponse.builder()
                .overview(DashboardDtos.DashboardStatsResponse.OverviewStats.builder()
                        .totalTasks(total)
                        .completedTasks(completed)
                        .pendingTasks(pending)
                        .inProgressTasks(inProgress)
                        .teamPerformance(teamPerformance)
                        .myPerformance(user.getPerformanceScore())
                        .build())
                .weeklyProgress(weeklyProgress)
                .productivityData(buildHourlyProductivity())
                .taskDistribution(DashboardDtos.DashboardStatsResponse.TaskDistribution.builder()
                        .completed(completed)
                        .inProgress(inProgress)
                        .pending(pending)
                        .build())
                .priorityBreakdown(priorityBreakdown)
                .recentTasks(recentTasks)
                .teamActivity(teamActivity)
                .build();
    }

    // ── Team performance ──────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardDtos.TeamPerformanceResponse getTeamPerformance(Long managerId,
                                                                    String startDate,
                                                                    String endDate) {
        List<User> teamMembers = userRepository.findByProjectId(managerId);

        List<DashboardDtos.TeamPerformanceResponse.MemberPerformance> members =
                teamMembers.stream().map(u -> {
                    long done  = taskRepository.countCompletedByUser(u.getId());
                    long total = taskRepository.countTotalByUser(u.getId());
                    return DashboardDtos.TeamPerformanceResponse.MemberPerformance.builder()
                            .userId(u.getId())
                            .name(u.getName())
                            .avatar(u.getAvatar())
                            .designation(u.getDesignation())
                            .performanceScore(u.getPerformanceScore())
                            .tasksCompleted(done)
                            .totalTasks(total)
                            .level(u.getLevel())
                            .xp(u.getXp())
                            .build();
                }).toList();

        BigDecimal avg = members.isEmpty() ? BigDecimal.ZERO
                : members.stream()
                  .map(DashboardDtos.TeamPerformanceResponse.MemberPerformance::getPerformanceScore)
                  .filter(Objects::nonNull)
                  .reduce(BigDecimal.ZERO, BigDecimal::add)
                  .divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);

        List<DashboardDtos.TeamPerformanceResponse.MemberPerformance> top3 =
                members.stream()
                        .sorted(Comparator.comparing(
                                DashboardDtos.TeamPerformanceResponse.MemberPerformance::getPerformanceScore,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                        .limit(3)
                        .toList();

        return DashboardDtos.TeamPerformanceResponse.builder()
                .averagePerformance(avg)
                .members(members)
                .topPerformers(top3)
                .weeklyTrends(List.of()) // populated in Phase 2 from performance_history
                .build();
    }

    // ── Project analytics ─────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardDtos.ProjectAnalyticsResponse getProjectAnalytics(Long projectId,
                                                                      Long callerId) {
        Project project = projectRepository.findByIdAndDeletedAtIsNull(projectId)
                .orElseThrow(() -> new ResourceNotFoundException("Project", projectId));

        long totalTasks    = project.getTaskCount();
        long completedTasks = projectRepository.countCompletedTasks(projectId);
        BigDecimal hours   = projectRepository.sumLoggedHoursByProject(projectId);

        return DashboardDtos.ProjectAnalyticsResponse.builder()
                .projectId(projectId)
                .projectName(project.getName())
                .progress(project.getProgress())
                .totalTasks(totalTasks)
                .completedTasks(completedTasks)
                .totalLoggedHours(hours != null ? hours : BigDecimal.ZERO)
                .build();
    }

    // ── User analytics ────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardDtos.UserAnalyticsResponse getUserAnalytics(Long userId, String period) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        long total     = taskRepository.countTotalByUser(userId);
        long completed = taskRepository.countCompletedByUser(userId);

        BigDecimal completionRate = total > 0
                ? BigDecimal.valueOf(completed * 100.0 / total).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        BigDecimal totalHours = workLogRepository.sumHoursByUserAndDateRange(userId, null, null);

        // Performance history for chart
        LocalDate since = "YEAR".equalsIgnoreCase(period)
                ? LocalDate.now().minusMonths(12)
                : LocalDate.now().minusMonths(6);

        List<DashboardDtos.UserAnalyticsResponse.PerformancePoint> history =
                performanceHistoryRepository.findMonthlyHistorySince(userId, since)
                        .stream()
                        .map(ph -> DashboardDtos.UserAnalyticsResponse.PerformancePoint.builder()
                                .period(ph.getPeriodDate().getMonth()
                                        .getDisplayName(TextStyle.SHORT, Locale.ENGLISH))
                                .score(ph.getPerformanceScore())
                                .tasksCompleted(ph.getTasksCompleted() != null
                                        ? ph.getTasksCompleted().longValue() : 0L)
                                .build())
                        .toList();

        return DashboardDtos.UserAnalyticsResponse.builder()
                .userId(userId)
                .userName(user.getName())
                .performanceScore(user.getPerformanceScore())
                .totalTasksAssigned(total)
                .totalTasksCompleted(completed)
                .completionRate(completionRate)
                .totalHoursLogged(totalHours != null ? totalHours : BigDecimal.ZERO)
                .performanceHistory(history)
                .projectHoursBreakdown(List.of())
                .build();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private List<DashboardDtos.DashboardStatsResponse.DailyProgress> buildWeeklyProgress(
            Long userId) {
        LocalDate weekStart = LocalDate.now().with(DayOfWeek.MONDAY);
        List<String> days = List.of("Mon","Tue","Wed","Thu","Fri","Sat","Sun");
        List<DashboardDtos.DashboardStatsResponse.DailyProgress> result = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            result.add(DashboardDtos.DashboardStatsResponse.DailyProgress.builder()
                    .day(days.get(i))
                    .tasks(0L)
                    .completed(0L)
                    .build());
        }
        return result;
    }

    private List<DashboardDtos.DashboardStatsResponse.HourlyProductivity> buildHourlyProductivity() {
        // Static productivity curve — Phase 2: derive from actual work log timestamps
        List<String> hours = List.of("9AM","10AM","11AM","12PM","1PM","2PM","3PM","4PM","5PM");
        int[] scores = {55, 75, 85, 65, 60, 70, 80, 75, 55};
        List<DashboardDtos.DashboardStatsResponse.HourlyProductivity> result = new ArrayList<>();
        for (int i = 0; i < hours.size(); i++) {
            result.add(DashboardDtos.DashboardStatsResponse.HourlyProductivity.builder()
                    .hour(hours.get(i))
                    .productivity(scores[i])
                    .build());
        }
        return result;
    }

    private List<DashboardDtos.DashboardStatsResponse.TeamActivityItem> buildTeamActivity(
            Long managerId) {
        return activityLogRepository
                .findRecentTeamActivity(managerId, PageRequest.of(0, 6))
                .stream()
                .map(al -> DashboardDtos.DashboardStatsResponse.TeamActivityItem.builder()
                        .userId(al.getUser().getId())
                        .userName(al.getUser().getName())
                        .userAvatar(al.getUser().getAvatar())
                        .action(al.getAction().toLowerCase().replace("_", " "))
                        .timeAgo(timeAgo(al.getCreatedAt()))
                        .build())
                .toList();
    }

    private String timeAgo(java.time.LocalDateTime time) {
        Duration d = Duration.between(time, LocalDateTime.now());
        if (d.toMinutes() < 1)  return "just now";
        if (d.toMinutes() < 60) return d.toMinutes() + "m ago";
        if (d.toHours()   < 24) return d.toHours()   + "h ago";
        return d.toDays() + "d ago";
    }
}