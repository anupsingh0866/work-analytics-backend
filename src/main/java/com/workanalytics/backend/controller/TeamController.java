package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.dashboard.DashboardDtos;
import com.workanalytics.backend.dto.user.UserDtos;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.TeamService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * GET /api/v1/team                        — team members (filter by projectId optional)
 * GET /api/v1/team/performance            — team performance analytics
 * GET /api/v1/team/workload               — individual user workload
 * GET /api/v1/team/{userId}              — team member detail
 */
@RestController
@RequestMapping("/api/v1/team")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService  teamService;
    private final SecurityUtil securityUtil;

    // GET /api/v1/team?projectId=1
    // Manager: sees all team members (optionally filtered by project)
    // Employee: sees members of their projects
    @GetMapping
    public ResponseEntity<ApiResponse<List<UserDtos.UserResponse>>> getTeamMembers(
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String search,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                teamService.getTeamMembers(callerId, isManager, projectId, search)));
    }

    // GET /api/v1/team/{userId} — member detail with their tasks and activity
    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> getMemberDetail(
            @PathVariable Long userId,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                teamService.getMemberDetail(userId, callerId)));
    }

    // GET /api/v1/team/performance?projectId=1&period=MONTH
    @GetMapping("/performance")
    public ResponseEntity<ApiResponse<DashboardDtos.TeamPerformanceResponse>> getTeamPerformance(
            @RequestParam(required = false) Long   projectId,
            @RequestParam(defaultValue = "MONTH")  String period,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long managerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                teamService.getTeamPerformance(managerId, projectId, period)));
    }

    // GET /api/v1/team/workload?userId=2
    @GetMapping("/workload")
    public ResponseEntity<ApiResponse<DashboardDtos.UserWorkloadResponse>> getUserWorkload(
            @RequestParam Long userId,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        // Employees can only see their own workload
        Long targetUserId = isManager ? userId : callerId;
        return ResponseEntity.ok(ApiResponse.ok(
                teamService.getUserWorkload(targetUserId)));
    }
}
