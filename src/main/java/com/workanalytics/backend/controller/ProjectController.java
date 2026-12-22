package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.project.ProjectDtos;
import com.workanalytics.backend.enums.ProjectStatus;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

/**
 * GET    /api/v1/projects                          — list projects (manager=all, employee=assigned)
 * GET    /api/v1/projects/{id}                     — get project detail
 * POST   /api/v1/projects                          — create project (manager only)
 * PUT    /api/v1/projects/{id}                     — update project (manager only)
 * DELETE /api/v1/projects/{id}                     — soft delete (manager only)
 * PATCH  /api/v1/projects/{id}/status              — update status (manager only)
 * POST   /api/v1/projects/{id}/members             — add members (manager only)
 * DELETE /api/v1/projects/{id}/members/{userId}    — remove member (manager only)
 * GET    /api/v1/projects/{id}/statistics          — project stats
 */
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;
    private final SecurityUtil   securityUtil;

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ProjectDtos.ProjectResponse>>> getAllProjects(
            @RequestParam(required = false) ProjectStatus status,
            @RequestParam(required = false) String        search,
            @RequestParam(defaultValue = "1")  int        page,
            @RequestParam(defaultValue = "10") int        limit,
            HttpServletRequest request) {

        Long     callerId = securityUtil.currentUserId(request);
        boolean  isManager = securityUtil.isManager(request);

        return ResponseEntity.ok(ApiResponse.ok(
                projectService.getAllProjects(callerId, isManager, status, search, page, limit)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectResponse>> getProjectById(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(projectService.getProjectById(id, callerId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectResponse>> createProject(
            @Valid @RequestBody ProjectDtos.CreateProjectRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long managerId = securityUtil.currentUserId(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(projectService.createProject(req, managerId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectResponse>> updateProject(
            @PathVariable Long id,
            @Valid @RequestBody ProjectDtos.UpdateProjectRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(projectService.updateProject(id, req, callerId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteProject(
            @PathVariable Long id,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        projectService.deleteProject(id, callerId);
        return ResponseEntity.ok(ApiResponse.ok("Project deleted successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody ProjectDtos.UpdateProjectStatusRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                projectService.updateProjectStatus(id, req, callerId)));
    }

    @PostMapping("/{id}/members")
    public ResponseEntity<ApiResponse<String>> addMembers(
            @PathVariable Long id,
            @Valid @RequestBody ProjectDtos.AddMembersRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        projectService.addMembers(id, req, callerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Members added successfully"));
    }

    @DeleteMapping("/{id}/members/{userId}")
    public ResponseEntity<ApiResponse<String>> removeMember(
            @PathVariable Long id,
            @PathVariable Long userId,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        projectService.removeMember(id, userId, callerId);
        return ResponseEntity.ok(ApiResponse.ok("Member removed successfully"));
    }

    @GetMapping("/{id}/statistics")
    public ResponseEntity<ApiResponse<ProjectDtos.ProjectStatsResponse>> getStatistics(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                projectService.getProjectStatistics(id, callerId)));
    }
}
