package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

/**
 * POST /api/v1/reports/tasks         — generate task report
 * POST /api/v1/reports/performance   — generate performance report
 * POST /api/v1/reports/timesheet     — generate timesheet report
 * GET  /api/v1/reports/export        — export raw data (CSV/JSON)
 *
 * All report endpoints are manager-only except timesheet
 * (employees can export their own timesheet).
 */
@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final ReportService reportService;
    private final SecurityUtil  securityUtil;

    // POST /api/v1/reports/tasks
    @PostMapping("/tasks")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateTaskReport(
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.generateTaskReport(req, callerId)));
    }

    // POST /api/v1/reports/performance
    @PostMapping("/performance")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generatePerformanceReport(
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.generatePerformanceReport(req, callerId)));
    }

    // POST /api/v1/reports/timesheet
    // Managers: any user; Employees: only own
    @PostMapping("/timesheet")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generateTimesheet(
            @RequestBody Map<String, Object> req,
            HttpServletRequest request) {
        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                reportService.generateTimesheet(req, callerId, isManager)));
    }

    // GET /api/v1/reports/export?type=TASKS&format=CSV&projectId=1
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportData(
            @RequestParam              String    type,
            @RequestParam(defaultValue = "CSV")  String format,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            HttpServletRequest request) {

        Long    callerId  = securityUtil.currentUserId(request);
        boolean isManager = securityUtil.isManager(request);

        byte[] data = reportService.exportData(
                type, format, projectId, userId, startDate, endDate, callerId, isManager);

        String contentType = "CSV".equalsIgnoreCase(format)
                ? "text/csv"
                : "application/json";

        String filename = type.toLowerCase() + "_export." + format.toLowerCase();

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType(contentType))
                .body(data);
    }
}
