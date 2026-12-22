package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.project.ProjectDtos;
import com.workanalytics.backend.enums.ProjectStatus;

public interface ProjectService {

    PageResponse<ProjectDtos.ProjectResponse> getAllProjects(
            Long callerId, boolean isManager,
            ProjectStatus status, String search, int page, int limit);

    ProjectDtos.ProjectResponse getProjectById(Long id, Long callerId);

    ProjectDtos.ProjectResponse createProject(ProjectDtos.CreateProjectRequest req, Long managerId);

    ProjectDtos.ProjectResponse updateProject(Long id, ProjectDtos.UpdateProjectRequest req,
                                              Long callerId);

    void deleteProject(Long id, Long callerId);

    ProjectDtos.ProjectResponse updateProjectStatus(Long id,
                                                    ProjectDtos.UpdateProjectStatusRequest req,
                                                    Long callerId);

    void addMembers(Long projectId, ProjectDtos.AddMembersRequest req, Long callerId);

    void removeMember(Long projectId, Long userId, Long callerId);

    ProjectDtos.ProjectStatsResponse getProjectStatistics(Long projectId, Long callerId);
}
