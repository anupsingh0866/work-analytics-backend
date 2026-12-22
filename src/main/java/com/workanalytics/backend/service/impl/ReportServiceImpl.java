package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.exception.BadRequestException;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final TaskRepository    taskRepository;
    private final WorkLogRepository workLogRepository;
    private final UserRepository    userRepository;
    private final ProjectRepository projectRepository;

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ISO_LOCAL_DATE;

    // ── Task report ───────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> generateTaskReport(Map<String, Object> req, Long callerId) {
        Long       projectId = getLong(req, "projectId");
        LocalDate  startDate = getDate(req, "startDate");
        LocalDate  endDate   = getDate(req, "endDate");

        var tasks = taskRepository.findAllFiltered(
                projectId, null, null, null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 1000))
                .getContent();

        long total     = tasks.size();
        long completed = tasks.stream().filter(t -> t.getStatus().name().equals("DONE")).count();
        long inProgress= tasks.stream().filter(t -> t.getStatus().name().equals("IN_PROGRESS")).count();
        long pending   = tasks.stream().filter(t -> t.getStatus().name().equals("TO_DO")).count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("generatedAt",   LocalDateTime.now().toString());
        result.put("generatedBy",   callerId);
        result.put("projectId",     projectId);
        result.put("dateRange",     Map.of("from", startDate, "to", endDate));
        result.put("summary",       Map.of(
                "total", total,
                "completed", completed,
                "inProgress", inProgress,
                "pending", pending,
                "completionRate", total > 0
                        ? BigDecimal.valueOf(completed * 100.0 / total).setScale(1,
                                java.math.RoundingMode.HALF_UP) + "%" : "0%"
        ));
        result.put("tasks", tasks.stream().map(t -> Map.of(
                "id",          t.getId(),
                "title",       t.getTitle(),
                "status",      t.getStatus().name(),
                "priority",    t.getPriority().name(),
                "progress",    t.getProgress(),
                "assignee",    t.getAssignedTo() != null ? t.getAssignedTo().getName() : "Unassigned",
                "dueDate",     t.getDueDate() != null ? t.getDueDate().format(DATE_FMT) : "",
                "loggedHours", t.getLoggedHours()
        )).toList());

        return result;
    }

    // ── Performance report ────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> generatePerformanceReport(Map<String, Object> req, Long callerId) {
        Long projectId = getLong(req, "projectId");

        List<User> members = projectId != null
                ? userRepository.findByProjectId(projectId)
                : userRepository.findAllActiveEmployees().stream()
                        .map(s -> userRepository.findByIdAndDeletedAtIsNull(s.getId()).orElse(null))
                        .filter(Objects::nonNull)
                        .toList();

        List<Map<String, Object>> memberReports = members.stream().map(u -> {
            long done  = taskRepository.countCompletedByUser(u.getId());
            long total = taskRepository.countTotalByUser(u.getId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("userId",       u.getId());
            m.put("name",         u.getName());
            m.put("department",   u.getDepartment());
            m.put("designation",  u.getDesignation());
            m.put("performance",  u.getPerformanceScore());
            m.put("tasksCompleted", done);
            m.put("totalTasks",   total);
            m.put("level",        u.getLevel());
            m.put("xp",           u.getXp());
            return m;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("generatedAt", LocalDateTime.now().toString());
        result.put("generatedBy", callerId);
        result.put("projectId",   projectId);
        result.put("teamSize",    members.size());
        result.put("members",     memberReports);
        return result;
    }

    // ── Timesheet ─────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> generateTimesheet(Map<String, Object> req,
                                                  Long callerId, boolean isManager) {
        Long      targetUserId = getLong(req, "userId");
        LocalDate startDate    = getDate(req, "startDate");
        LocalDate endDate      = getDate(req, "endDate");

        // Employees can only generate their own timesheet
        Long userId = (isManager && targetUserId != null) ? targetUserId : callerId;

        List<WorkLog> logs = workLogRepository.findForTimesheet(userId, startDate, endDate);

        BigDecimal totalHours = logs.stream()
                .map(WorkLog::getHours)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        User user = userRepository.findByIdAndDeletedAtIsNull(userId).orElseThrow();

        List<Map<String, Object>> entries = logs.stream().map(wl -> {
            Map<String, Object> e = new LinkedHashMap<>();
            e.put("date",        wl.getLogDate().format(DATE_FMT));
            e.put("taskId",      wl.getTask().getId());
            e.put("taskTitle",   wl.getTask().getTitle());
            e.put("projectName", wl.getProject().getName());
            e.put("hours",       wl.getHours());
            e.put("description", wl.getDescription() != null ? wl.getDescription() : "");
            return e;
        }).toList();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("generatedAt", LocalDateTime.now().toString());
        result.put("userId",      userId);
        result.put("userName",    user.getName());
        result.put("dateRange",   Map.of("from", startDate, "to", endDate));
        result.put("totalHours",  totalHours);
        result.put("entries",     entries);
        return result;
    }

    // ── Export (CSV / JSON) ───────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public byte[] exportData(String type, String format, Long projectId, Long userId,
                             LocalDate startDate, LocalDate endDate,
                             Long callerId, boolean isManager) {
        return switch (type.toUpperCase()) {
            case "TASKS"    -> exportTasks(format, projectId, isManager ? null : callerId);
            case "WORKLOGS" -> exportWorkLogs(format,
                    isManager ? userId : callerId, projectId, startDate, endDate);
            default -> throw new BadRequestException("Unsupported export type: " + type);
        };
    }

    // ── Private helpers ───────────────────────────────────────────────────────

    private byte[] exportTasks(String format, Long projectId, Long assignedTo) {
        var tasks = taskRepository.findAllFiltered(
                projectId, assignedTo, null, null, null, null,
                org.springframework.data.domain.PageRequest.of(0, 5000))
                .getContent();

        if ("CSV".equalsIgnoreCase(format)) {
            StringBuilder csv = new StringBuilder();
            csv.append("ID,Title,Status,Priority,Progress,AssignedTo,DueDate,LoggedHours\n");
            tasks.forEach(t -> csv.append(String.join(",",
                    String.valueOf(t.getId()),
                    escape(t.getTitle()),
                    t.getStatus().name(),
                    t.getPriority().name(),
                    t.getProgress().toPlainString(),
                    t.getAssignedTo() != null ? escape(t.getAssignedTo().getName()) : "Unassigned",
                    t.getDueDate() != null ? t.getDueDate().format(DATE_FMT) : "",
                    t.getLoggedHours().toPlainString()
            )).append("\n"));
            return csv.toString().getBytes(StandardCharsets.UTF_8);
        }

        // JSON fallback
        return toJson(tasks.stream().map(t -> Map.of(
                "id", t.getId(), "title", t.getTitle(),
                "status", t.getStatus().name(), "priority", t.getPriority().name()
        )).toList()).getBytes(StandardCharsets.UTF_8);
    }

    private byte[] exportWorkLogs(String format, Long userId, Long projectId,
                                   LocalDate startDate, LocalDate endDate) {
        var logs = workLogRepository.findAllFiltered(
                userId, projectId, null, startDate, endDate,
                org.springframework.data.domain.PageRequest.of(0, 5000))
                .getContent();

        if ("CSV".equalsIgnoreCase(format)) {
            StringBuilder csv = new StringBuilder();
            csv.append("ID,Date,User,Task,Project,Hours,Description\n");
            logs.forEach(wl -> csv.append(String.join(",",
                    String.valueOf(wl.getId()),
                    wl.getLogDate().format(DATE_FMT),
                    escape(wl.getUser().getName()),
                    escape(wl.getTask().getTitle()),
                    escape(wl.getProject().getName()),
                    wl.getHours().toPlainString(),
                    wl.getDescription() != null ? escape(wl.getDescription()) : ""
            )).append("\n"));
            return csv.toString().getBytes(StandardCharsets.UTF_8);
        }

        return toJson(logs.stream().map(wl -> Map.of(
                "id", wl.getId(), "date", wl.getLogDate(),
                "hours", wl.getHours(), "user", wl.getUser().getName()
        )).toList()).getBytes(StandardCharsets.UTF_8);
    }

    /** Minimal JSON serialisation without extra dependencies. */
    private String toJson(Object obj) {
        if (obj instanceof List<?> list) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                sb.append(toJson(list.get(i)));
                if (i < list.size() - 1) sb.append(",");
            }
            return sb.append("]").toString();
        }
        if (obj instanceof Map<?, ?> map) {
            StringBuilder sb = new StringBuilder("{");
            var entries = new ArrayList<>(map.entrySet());
            for (int i = 0; i < entries.size(); i++) {
                var e = entries.get(i);
                sb.append("\"").append(e.getKey()).append("\":")
                  .append(toJson(e.getValue()));
                if (i < entries.size() - 1) sb.append(",");
            }
            return sb.append("}").toString();
        }
        if (obj instanceof String s)  return "\"" + s.replace("\"", "\\\"") + "\"";
        if (obj == null)              return "null";
        return obj.toString();
    }

    /** Wrap a CSV cell in quotes if it contains commas or quotes. */
    private String escape(String val) {
        if (val == null) return "";
        if (val.contains(",") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }

    private Long getLong(Map<String, Object> req, String key) {
        Object v = req.get(key);
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.parseLong(v.toString()); } catch (NumberFormatException e) { return null; }
    }

    private LocalDate getDate(Map<String, Object> req, String key) {
        Object v = req.get(key);
        if (v == null) return null;
        try { return LocalDate.parse(v.toString(), DATE_FMT); } catch (Exception e) { return null; }
    }
}
