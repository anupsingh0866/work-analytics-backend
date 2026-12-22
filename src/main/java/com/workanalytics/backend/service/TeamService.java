package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.dashboard.DashboardDtos;
import com.workanalytics.backend.dto.user.UserDtos;

import java.util.List;

public interface TeamService {

    List<UserDtos.UserResponse>            getTeamMembers(Long callerId, boolean isManager,
                                                           Long projectId, String search);

    UserDtos.UserResponse                  getMemberDetail(Long userId, Long callerId);

    DashboardDtos.TeamPerformanceResponse  getTeamPerformance(Long managerId,
                                                               Long projectId, String period);

    DashboardDtos.UserWorkloadResponse     getUserWorkload(Long userId);
}
