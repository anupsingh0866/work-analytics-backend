package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.task.TaskDtos;
import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.enums.TaskType;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.TaskService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * GET    /api/v1/tasks                                — filtered list (all roles)
 * GET    /api/v1/tasks/{id}                           — task detail
 * POST   /api/v1/tasks                                — create task
 * PUT    /api/v1/tasks/{id}                           — update task
 * DELETE /api/v1/tasks/{id}                           — soft delete
 * PATCH  /api/v1/tasks/{id}/status                   — update status
 * PATCH  /api/v1/tasks/{id}/progress                 — update progress
 * PATCH  /api/v1/tasks/{id}/assign                   — reassign (manager only)
 *
 * POST   /api/v1/tasks/{id}/subtasks                 — create subtask
 * PUT    /api/v1/tasks/{id}/subtasks/{subId}         — update subtask
 *
 * GET    /api/v1/tasks/{id}/comments                 — list comments
 * POST   /api/v1/tasks/{id}/comments                 — add comment
 *
 * POST   /api/v1/tasks/{id}/attachments              — upload attachment
 * DELETE /api/v1/tasks/{id}/attachments/{attachId}   — delete attachment
 *
 * POST   /api/v1/tasks/{id}/watchers                 — watch task
 * DELETE /api/v1/tasks/{id}/watchers/{userId}        — unwatch
 */
@RestController
@RequestMapping("/api/v1/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService  taskService;
    private final SecurityUtil securityUtil;

    // -------------------------------------------------------------------------
    // Core CRUD
    // -------------------------------------------------------------------------

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<TaskDtos.TaskResponse>>> getAllTasks(
            @RequestParam(required = false) Long          projectId,
            @RequestParam(required = false) Long          assignedTo,
            @RequestParam(required = false) TaskStatus    status,
            @RequestParam(required = false) TaskType      type,
            @RequestParam(required = false) PriorityLevel priority,
            @RequestParam(required = false) String        search,
            @RequestParam(defaultValue = "1")  int        page,
            @RequestParam(defaultValue = "10") int        limit,
            HttpServletRequest request) {

        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);

        return ResponseEntity.ok(ApiResponse.ok(
                taskService.getAllTasks(callerId, isManager,
                        projectId, assignedTo, status, type, priority, search, page, limit)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> getTaskById(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(taskService.getTaskById(id, callerId)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> createTask(
            @Valid @RequestBody TaskDtos.CreateTaskRequest req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(taskService.createTask(req, callerId, isManager)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> updateTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDtos.UpdateTaskRequest req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.updateTask(id, req, callerId, isManager)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteTask(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        taskService.deleteTask(id, callerId, isManager);
        return ResponseEntity.ok(ApiResponse.ok("Task deleted successfully"));
    }

    // -------------------------------------------------------------------------
    // Status / Progress / Assignment
    // -------------------------------------------------------------------------

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody TaskDtos.UpdateTaskStatusRequest req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.updateTaskStatus(id, req, callerId, isManager)));
    }

    @PatchMapping("/{id}/progress")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> updateProgress(
            @PathVariable Long id,
            @Valid @RequestBody TaskDtos.UpdateTaskProgressRequest req,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.updateTaskProgress(id, req, callerId)));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> assignTask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDtos.AssignTaskRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.assignTask(id, req, callerId)));
    }

    // -------------------------------------------------------------------------
    // Subtasks
    // -------------------------------------------------------------------------

    @PostMapping("/{id}/subtasks")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> createSubtask(
            @PathVariable Long id,
            @Valid @RequestBody TaskDtos.CreateSubtaskRequest req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(taskService.createSubtask(id, req, callerId, isManager)));
    }

    @PutMapping("/{id}/subtasks/{subId}")
    public ResponseEntity<ApiResponse<TaskDtos.TaskResponse>> updateSubtask(
            @PathVariable Long id,
            @PathVariable Long subId,
            @Valid @RequestBody TaskDtos.UpdateTaskRequest req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.updateTask(subId, req, callerId, isManager)));
    }

    // -------------------------------------------------------------------------
    // Comments
    // -------------------------------------------------------------------------

    @GetMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<PageResponse<TaskDtos.CommentResponse>>> getComments(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1")  int page,
            @RequestParam(defaultValue = "20") int limit,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                taskService.getComments(id, callerId, page, limit)));
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<ApiResponse<TaskDtos.CommentResponse>> addComment(
            @PathVariable Long id,
            @Valid @RequestBody TaskDtos.CreateCommentRequest req,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(taskService.addComment(id, req, callerId)));
    }

    // -------------------------------------------------------------------------
    // Attachments
    // -------------------------------------------------------------------------

    @PostMapping(value = "/{id}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<TaskDtos.AttachmentResponse>> uploadAttachment(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(taskService.uploadAttachment(id, file, callerId)));
    }

    @DeleteMapping("/{id}/attachments/{attachId}")
    public ResponseEntity<ApiResponse<String>> deleteAttachment(
            @PathVariable Long id,
            @PathVariable Long attachId,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        taskService.deleteAttachment(id, attachId, callerId, isManager);
        return ResponseEntity.ok(ApiResponse.ok("Attachment deleted"));
    }

    // -------------------------------------------------------------------------
    // Watchers
    // -------------------------------------------------------------------------

    @PostMapping("/{id}/watchers")
    public ResponseEntity<ApiResponse<String>> watchTask(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        taskService.addWatcher(id, callerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Now watching this task"));
    }

    @DeleteMapping("/{id}/watchers/{userId}")
    public ResponseEntity<ApiResponse<String>> unwatchTask(
            @PathVariable Long id,
            @PathVariable Long userId,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        // Can remove own watcher or manager can remove any
        securityUtil.requireOwnerOrManager(request, userId);
        taskService.removeWatcher(id, userId);
        return ResponseEntity.ok(ApiResponse.ok("Unwatched task"));
    }
}
