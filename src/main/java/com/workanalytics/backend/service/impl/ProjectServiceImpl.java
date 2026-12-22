package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.project.ProjectDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.ProjectMemberRole;
import com.workanalytics.backend.enums.ProjectStatus;
import com.workanalytics.backend.exception.*;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.AchievementService;
import com.workanalytics.backend.service.ProjectService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository       projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final UserRepository          userRepository;
    private final TaskRepository          taskRepository;
    private final WorkLogRepository       workLogRepository;
    private final AchievementService      achievementService;

    // ── Listing ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PageResponse<ProjectDtos.ProjectResponse> getAllProjects(
            Long callerId, boolean isManager,
            ProjectStatus status, String search, int page, int limit) {

        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<Project> result = isManager
                ? projectRepository.findAllByManagerFiltered(callerId, status, search, pageable)
                : projectRepository.findAllByMemberFiltered(callerId, status, search, pageable);

        return PageResponse.of(result.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDtos.ProjectResponse getProjectById(Long id, Long callerId) {
        Project project = findActiveProject(id);
        assertAccess(project, callerId);
        return toResponse(project);
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public ProjectDtos.ProjectResponse createProject(ProjectDtos.CreateProjectRequest req,
                                                      Long managerId) {
        User manager = userRepository.findByIdAndDeletedAtIsNull(managerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", managerId));

        Project project = Project.builder()
                .name(req.getName())
                .description(req.getDescription())
                .status(req.getStatus() != null ? req.getStatus() : ProjectStatus.TO_DO)
                .priority(req.getPriority())
                .manager(manager)
                .startDate(req.getStartDate())
                .endDate(req.getEndDate())
                .budget(req.getBudget())
                .color(req.getColor() != null ? req.getColor() : "#9b87f5")
                .icon(req.getIcon())
                .isArchived(false)
                // ✅ CRITICAL FIX
                .progress(BigDecimal.ZERO)
                .taskCount(0)
                .completedTaskCount(0)
                .spentAmount(BigDecimal.ZERO)

                .build();


        projectRepository.save(project);

        // Auto-add manager as OWNER
        addMemberInternal(project, manager, ProjectMemberRole.OWNER);

        // Add any additional members
        if (req.getTeamMemberIds() != null) {
            for (Long userId : req.getTeamMemberIds()) {
                if (!userId.equals(managerId)) {
                    userRepository.findByIdAndDeletedAtIsNull(userId).ifPresent(
                            u -> addMemberInternal(project, u, ProjectMemberRole.MEMBER));
                }
            }
        }

        log.info("Project '{}' created by manager {}", project.getName(), managerId);
        return toResponse(project);
    }

    @Override
    @Transactional
    public ProjectDtos.ProjectResponse updateProject(Long id, ProjectDtos.UpdateProjectRequest req,
                                                      Long callerId) {
        Project project = findActiveProject(id);
        assertManagerOwns(project, callerId);

        if (req.getName()            != null) project.setName(req.getName());
        if (req.getDescription()     != null) project.setDescription(req.getDescription());
        if (req.getPriority()        != null) project.setPriority(req.getPriority());
        if (req.getStartDate()       != null) project.setStartDate(req.getStartDate());
        if (req.getEndDate()         != null) project.setEndDate(req.getEndDate());
        if (req.getActualStartDate() != null) project.setActualStartDate(req.getActualStartDate());
        if (req.getActualEndDate()   != null) project.setActualEndDate(req.getActualEndDate());
        if (req.getBudget()          != null) project.setBudget(req.getBudget());
        if (req.getColor()           != null) project.setColor(req.getColor());
        if (req.getIcon()            != null) project.setIcon(req.getIcon());
        if (req.getIsArchived()      != null) project.setIsArchived(req.getIsArchived());

        projectRepository.save(project);
        return toResponse(project);
    }

    @Override
    @Transactional
    public void deleteProject(Long id, Long callerId) {
        Project project = findActiveProject(id);
        assertManagerOwns(project, callerId);
        projectRepository.softDeleteById(id, LocalDateTime.now());
        log.info("Project {} soft-deleted by {}", id, callerId);
    }

    @Override
    @Transactional
    public ProjectDtos.ProjectResponse updateProjectStatus(Long id,
                                                            ProjectDtos.UpdateProjectStatusRequest req,
                                                            Long callerId) {
        Project project = findActiveProject(id);
        assertManagerOwns(project, callerId);
        project.setStatus(req.getStatus());

        // Set actual completion date when project is marked COMPLETED
        if (req.getStatus() == ProjectStatus.COMPLETED && project.getActualEndDate() == null) {
            project.setActualEndDate(java.time.LocalDate.now());
            // Fire achievement evaluation for manager
            achievementService.onProjectCompleted(callerId, id);
        }

        projectRepository.save(project);
        return toResponse(project);
    }

    // ── Members ───────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void addMembers(Long projectId, ProjectDtos.AddMembersRequest req, Long callerId) {
        Project project = findActiveProject(projectId);
        assertManagerOwns(project, callerId);

        ProjectMemberRole role = req.getRole() != null
                ? req.getRole() : ProjectMemberRole.MEMBER;

        for (Long userId : req.getUserIds()) {
            if (projectMemberRepository.existsByProjectIdAndUserId(projectId, userId)) {
                continue; // already a member — silently skip
            }
            userRepository.findByIdAndDeletedAtIsNull(userId)
                    .ifPresent(u -> addMemberInternal(project, u, role));
        }
    }

    @Override
    @Transactional
    public void removeMember(Long projectId, Long userId, Long callerId) {
        Project project = findActiveProject(projectId);
        assertManagerOwns(project, callerId);

        // Cannot remove the OWNER
        projectMemberRepository.findByProjectIdAndUserId(projectId, userId)
                .ifPresent(pm -> {
                    if (pm.getRole() == ProjectMemberRole.OWNER) {
                        throw new BadRequestException("Cannot remove the project owner");
                    }
                    projectMemberRepository.deleteByProjectIdAndUserId(projectId, userId);
                });
    }

    // ── Statistics ────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProjectDtos.ProjectStatsResponse getProjectStatistics(Long projectId, Long callerId) {
        Project project = findActiveProject(projectId);
        assertAccess(project, callerId);

        Long completed   = projectRepository.countCompletedTasks(projectId);
        Long inProgress  = projectRepository.countInProgressTasks(projectId);
        Long pending     = projectRepository.countPendingTasks(projectId);
        Long members     = projectMemberRepository.countByProjectId(projectId);
        var  loggedHours = projectRepository.sumLoggedHoursByProject(projectId);

        return ProjectDtos.ProjectStatsResponse.builder()
                .projectId(project.getId())
                .projectName(project.getName())
                .progress(project.getProgress())
                .totalTasks(project.getTaskCount())
                .completedTasks(completed)
                .inProgressTasks(inProgress)
                .pendingTasks(pending)
                .totalMembers(members)
                .totalLoggedHours(loggedHours)
                .budget(project.getBudget())
                .spentAmount(project.getSpentAmount())
                .build();
    }

    // ── Internal helpers ──────────────────────────────────────────────────────

    private Project findActiveProject(Long id) {
        return projectRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("Project", id));
    }

    private void assertAccess(Project project, Long callerId) {
        boolean isManager = project.getManager().getId().equals(callerId);
        boolean isMember  = projectMemberRepository
                .existsByProjectIdAndUserId(project.getId(), callerId);
        if (!isManager && !isMember) {
            throw new ForbiddenException("You do not have access to this project");
        }
    }

    private void assertManagerOwns(Project project, Long callerId) {
        if (!project.getManager().getId().equals(callerId)) {
            throw new ForbiddenException("Only the project manager can perform this action");
        }
    }

    private void addMemberInternal(Project project, User user, ProjectMemberRole role) {
        ProjectMember member = ProjectMember.builder()
                .project(project)
                .user(user)
                .role(role)
                .joinedAt(LocalDateTime.now())
                .build();
        projectMemberRepository.save(member);
    }

    // ── Mapping ───────────────────────────────────────────────────────────────

    private ProjectDtos.ProjectResponse toResponse(Project project) {
        List<ProjectDtos.ProjectMemberResponse> members =
                projectMemberRepository.findByProjectIdOrderByJoinedAtAsc(project.getId())
                        .stream()
                        .map(pm -> ProjectDtos.ProjectMemberResponse.builder()
                                .userId(pm.getUser().getId())
                                .name(pm.getUser().getName())
                                .avatar(pm.getUser().getAvatar())
                                .email(pm.getUser().getEmail())
                                .role(pm.getRole())
                                .joinedAt(pm.getJoinedAt())
                                .build())
                        .toList();

        return ProjectDtos.ProjectResponse.builder()
                .id(project.getId())
                .name(project.getName())
                .description(project.getDescription())
                .status(project.getStatus())
                .priority(project.getPriority())
                .isArchived(project.getIsArchived())
                .managerId(project.getManager().getId())
                .managerName(project.getManager().getName())
                .managerAvatar(project.getManager().getAvatar())
                .startDate(project.getStartDate())
                .endDate(project.getEndDate())
                .actualStartDate(project.getActualStartDate())
                .actualEndDate(project.getActualEndDate())
                .progress(project.getProgress())
                .taskCount(project.getTaskCount())
                .completedTaskCount(project.getCompletedTaskCount())
                .budget(project.getBudget())
                .spentAmount(project.getSpentAmount())
                .color(project.getColor())
                .icon(project.getIcon())
                .teamMembers(members)
                .createdAt(project.getCreatedAt())
                .updatedAt(project.getUpdatedAt())
                .build();
    }
}
