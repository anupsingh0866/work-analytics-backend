package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.dashboard.DashboardDtos;

public interface DashboardService {

    DashboardDtos.DashboardStatsResponse  getStatistics(Long callerId, boolean isManager);

    DashboardDtos.TeamPerformanceResponse  getTeamPerformance(Long managerId,
                                                               String startDate, String endDate);

    DashboardDtos.ProjectAnalyticsResponse getProjectAnalytics(Long projectId, Long callerId);

    DashboardDtos.UserAnalyticsResponse    getUserAnalytics(Long userId, String period);
}
