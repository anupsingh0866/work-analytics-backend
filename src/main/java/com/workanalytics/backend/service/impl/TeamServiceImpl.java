package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.dashboard.DashboardDtos;
import com.workanalytics.backend.dto.user.UserDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.exception.ResourceNotFoundException;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private final UserRepository          userRepository;
    private final ProjectRepository       projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final TaskRepository          taskRepository;
    private final WorkLogRepository       workLogRepository;
    private final UserAchievementRepository userAchievementRepository;

    // ── GET /team ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<UserDtos.UserResponse> getTeamMembers(Long callerId, boolean isManager,
                                                       Long projectId, String search) {
        List<User> members;

        if (projectId != null) {
            // Filtered by specific project — available to both roles
            members = userRepository.findByProjectId(projectId);
        } else if (isManager) {
            // Manager sees all users in their projects
            members = userRepository.findAllActiveManagers();
            members.addAll(userRepository.findAllActiveEmployees());
        } else {
            // Employee sees members of their own projects
            List<Long> projectIds = projectMemberRepository.findByUserId(callerId)
                    .stream()
                    .map(pm -> pm.getProject().getId())
                    .distinct()
                    .toList();

            members = projectIds.stream()
                    .flatMap(pid -> userRepository.findByProjectId(pid).stream())
                    .distinct()
                    .toList();
        }

        // Apply search filter
        if (search != null && !search.isBlank()) {
            String lower = search.toLowerCase();
            members = members.stream()
                    .filter(u -> u.getName().toLowerCase().contains(lower)
                            || (u.getDesignation() != null
                                && u.getDesignation().toLowerCase().contains(lower)))
                    .toList();
        }

        return members.stream()
                .map(this::toUserResponse)
                .toList();
    }

    // ── GET /team/{userId} ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public UserDtos.UserResponse getMemberDetail(Long userId, Long callerId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return toUserResponse(user);
    }

    // ── GET /team/performance ─────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardDtos.TeamPerformanceResponse getTeamPerformance(Long managerId,
                                                                     Long projectId,
                                                                     String period) {
        List<User> members = projectId != null
                ? userRepository.findByProjectId(projectId)
                : userRepository.findByProjectId(managerId); // fallback to manager scope

        List<DashboardDtos.TeamPerformanceResponse.MemberPerformance> memberPerfs =
                members.stream().map(u -> {
                    long done   = taskRepository.countCompletedByUser(u.getId());
                    long total  = taskRepository.countTotalByUser(u.getId());

                    // Collect badge icons from unlocked achievements
                    List<String> badges = userAchievementRepository
                            .findByUserIdAndUnlockedTrueOrderByUnlockedAtDesc(u.getId())
                            .stream()
                            .limit(3)
                            .map(ua -> ua.getAchievement().getIcon())
                            .toList();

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
                            .badgeIcons(badges)
                            .build();
                }).toList();

        BigDecimal avg = memberPerfs.isEmpty() ? BigDecimal.ZERO
                : memberPerfs.stream()
                        .map(DashboardDtos.TeamPerformanceResponse.MemberPerformance::getPerformanceScore)
                        .filter(Objects::nonNull)
                        .reduce(BigDecimal.ZERO, BigDecimal::add)
                        .divide(BigDecimal.valueOf(memberPerfs.size()), 2, RoundingMode.HALF_UP);

        // Top 3 performers
        List<DashboardDtos.TeamPerformanceResponse.MemberPerformance> top3 =
                memberPerfs.stream()
                        .sorted(Comparator.comparing(
                                DashboardDtos.TeamPerformanceResponse.MemberPerformance::getPerformanceScore,
                                Comparator.nullsLast(Comparator.reverseOrder())))
                        .limit(3)
                        .toList();

        // Weekly trends (4 weeks)
        List<DashboardDtos.TeamPerformanceResponse.WeeklyTrend> trends = buildWeeklyTrends();

        return DashboardDtos.TeamPerformanceResponse.builder()
                .averagePerformance(avg)
                .members(memberPerfs)
                .topPerformers(top3)
                .weeklyTrends(trends)
                .build();
    }

    // ── GET /team/workload ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public DashboardDtos.UserWorkloadResponse getUserWorkload(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        long activeTasks   = taskRepository.countTotalByUser(userId)
                           - taskRepository.countCompletedByUser(userId);

        // All non-done tasks for the user
        var tasks = taskRepository.findAllFiltered(
                null, userId,
                null, null, null, null,
                PageRequest.of(0, 100))
                .getContent();

        LocalDate today = LocalDate.now();

        List<DashboardDtos.UserWorkloadResponse.WorkloadTask> workloadTasks = tasks.stream()
                .filter(t -> t.getStatus() != TaskStatus.DONE)
                .map(t -> {
                    boolean overdue = t.getDueDate() != null && t.getDueDate().isBefore(today);
                    return DashboardDtos.UserWorkloadResponse.WorkloadTask.builder()
                            .taskId(t.getId())
                            .title(t.getTitle())
                            .status(t.getStatus())
                            .priority(t.getPriority())
                            .progress(t.getProgress())
                            .dueDate(t.getDueDate())
                            .isOverdue(overdue)
                            .build();
                }).toList();

        long overdueCount = workloadTasks.stream()
                .filter(Boolean.TRUE::equals)
                .count();

        BigDecimal estimatedHours = tasks.stream()
                .filter(t -> t.getEstimatedHours() != null && t.getStatus() != TaskStatus.DONE)
                .map(Task::getEstimatedHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal loggedHours = workLogRepository.sumHoursByUserAndDateRange(userId, null, null);

        return DashboardDtos.UserWorkloadResponse.builder()
                .userId(userId)
                .userName(user.getName())
                .totalActiveTasks(activeTasks)
                .overdueTasksCount(overdueCount)
                .totalEstimatedHours(estimatedHours)
                .totalLoggedHours(loggedHours != null ? loggedHours : BigDecimal.ZERO)
                .tasks(workloadTasks)
                .build();
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private UserDtos.UserResponse toUserResponse(User user) {
        Long completed = userRepository.countCompletedTasksByUserId(user.getId());
        Long active    = userRepository.countActiveTasksByUserId(user.getId());

        return UserDtos.UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .canManageUsers(user.getCanManageUsers())
                .department(user.getDepartment())
                .designation(user.getDesignation())
                .location(user.getLocation())
                .bio(user.getBio())
                .status(user.getStatus())
                .isActive(user.getIsActive())
                .joiningDate(user.getJoiningDate())
                .lastActive(user.getLastActive())
                .level(user.getLevel())
                .xp(user.getXp())
                .nextLevelXp(user.getNextLevelXp())
                .performanceScore(user.getPerformanceScore())
                .tasksCompleted(completed)
                .activeTasks(active)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private List<DashboardDtos.TeamPerformanceResponse.WeeklyTrend> buildWeeklyTrends() {
        // Placeholder — Phase 2: derive from performance_history table (WEEKLY snapshots)
        return List.of(
                trend("Week 1", 78, 82),
                trend("Week 2", 82, 85),
                trend("Week 3", 80, 88),
                trend("Week 4", 85, 90)
        );
    }

    private DashboardDtos.TeamPerformanceResponse.WeeklyTrend trend(
            String week, int teamAvg, int myScore) {
        return DashboardDtos.TeamPerformanceResponse.WeeklyTrend.builder()
                .week(week)
                .teamAvg(BigDecimal.valueOf(teamAvg))
                .myScore(BigDecimal.valueOf(myScore))
                .build();
    }
}
