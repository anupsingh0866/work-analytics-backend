package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.dashboard.DashboardDtos;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.DashboardService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * GET /api/v1/dashboard/statistics          — main dashboard stats
 * GET /api/v1/dashboard/team-performance    — team performance (manager only)
 * GET /api/v1/dashboard/project-analytics   — per-project analytics
 * GET /api/v1/dashboard/user-analytics      — per-user analytics
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final SecurityUtil     securityUtil;

    // GET /api/v1/dashboard/statistics
    // Manager sees team-wide stats; Employee sees own stats
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponse<DashboardDtos.DashboardStatsResponse>> getStatistics(
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardService.getStatistics(callerId, isManager)));
    }

    // GET /api/v1/dashboard/team-performance?startDate=&endDate=
    // Manager only — shows all team members' performance
    @GetMapping("/team-performance")
    public ResponseEntity<ApiResponse<DashboardDtos.TeamPerformanceResponse>> getTeamPerformance(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long managerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardService.getTeamPerformance(managerId, startDate, endDate)));
    }

    // GET /api/v1/dashboard/project-analytics?projectId=1
    @GetMapping("/project-analytics")
    public ResponseEntity<ApiResponse<DashboardDtos.ProjectAnalyticsResponse>> getProjectAnalytics(
            @RequestParam Long projectId,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardService.getProjectAnalytics(projectId, callerId)));
    }

    // GET /api/v1/dashboard/user-analytics?userId=2&period=MONTH
    // Manager can view any user; Employee can only view self
    @GetMapping("/user-analytics")
    public ResponseEntity<ApiResponse<DashboardDtos.UserAnalyticsResponse>> getUserAnalytics(
            @RequestParam(required = false) Long   userId,
            @RequestParam(defaultValue = "MONTH")  String period,
            HttpServletRequest request) {

        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);

        // Employees can only view their own analytics
        Long targetUserId = (userId != null && isManager) ? userId : callerId;

        return ResponseEntity.ok(ApiResponse.ok(
                dashboardService.getUserAnalytics(targetUserId, period)));
    }
}
