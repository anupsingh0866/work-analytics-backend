package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.worklog.WorkLogDtos;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.WorkLogService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

/**
 * GET    /api/v1/work-logs             — filtered list
 * POST   /api/v1/work-logs             — log work
 * PUT    /api/v1/work-logs/{id}        — update log
 * DELETE /api/v1/work-logs/{id}        — soft delete
 * GET    /api/v1/work-logs/summary     — user work summary with project breakdown
 */
@RestController
@RequestMapping("/api/v1/work-logs")
@RequiredArgsConstructor
public class WorkLogController {

    private final WorkLogService workLogService;
    private final SecurityUtil   securityUtil;

    // GET /api/v1/work-logs/summary  (must be before /{id} to avoid path conflict)
    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<WorkLogDtos.WorkLogSummaryResponse>> getSummary(
            @RequestParam(required = false) Long      userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {

        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);

        // Employees can only see their own summary
        Long targetUserId = (userId != null && isManager) ? userId : callerId;

        return ResponseEntity.ok(ApiResponse.ok(
                workLogService.getSummary(targetUserId, startDate, endDate)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<WorkLogDtos.WorkLogResponse>>> getWorkLogs(
            @RequestParam(required = false) Long      userId,
            @RequestParam(required = false) Long      projectId,
            @RequestParam(required = false) Long      taskId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "1")  int    page,
            @RequestParam(defaultValue = "20") int    limit,
            HttpServletRequest request) {

        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);

        // Employees can only see their own logs
        Long filterUserId = isManager ? userId : callerId;

        return ResponseEntity.ok(ApiResponse.ok(
                workLogService.getWorkLogs(filterUserId, projectId, taskId,
                        startDate, endDate, page, limit)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WorkLogDtos.WorkLogResponse>> createWorkLog(
            @Valid @RequestBody WorkLogDtos.CreateWorkLogRequest req,
            HttpServletRequest request) {
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(workLogService.createWorkLog(req, callerId)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WorkLogDtos.WorkLogResponse>> updateWorkLog(
            @PathVariable Long id,
            @Valid @RequestBody WorkLogDtos.UpdateWorkLogRequest req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                workLogService.updateWorkLog(id, req, callerId, isManager)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<String>> deleteWorkLog(
            @PathVariable Long id,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        workLogService.deleteWorkLog(id, callerId, isManager);
        return ResponseEntity.ok(ApiResponse.ok("Work log deleted"));
    }
}
