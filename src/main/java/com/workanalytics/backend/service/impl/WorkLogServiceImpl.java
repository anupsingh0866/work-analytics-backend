package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.worklog.WorkLogDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.exception.*;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.WorkLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkLogServiceImpl implements WorkLogService {

    private final WorkLogRepository  workLogRepository;
    private final TaskRepository     taskRepository;
    private final ProjectRepository  projectRepository;
    private final UserRepository     userRepository;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<WorkLogDtos.WorkLogResponse> getWorkLogs(
            Long userId, Long projectId, Long taskId,
            LocalDate startDate, LocalDate endDate, int page, int limit) {

        Page<WorkLog> result = workLogRepository.findAllFiltered(
                userId, projectId, taskId, startDate, endDate,
                PageRequest.of(page - 1, limit));

        return PageResponse.of(result.map(this::toResponse));
    }

    @Override
    @Transactional(readOnly = true)
    public WorkLogDtos.WorkLogSummaryResponse getSummary(Long userId,
                                                          LocalDate startDate, LocalDate endDate) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));

        BigDecimal total     = workLogRepository.sumHoursByUserAndDateRange(userId, LocalDate.of(1970,1,1), LocalDate.now());
        BigDecimal filtered  = workLogRepository.sumHoursByUserAndDateRange(userId, startDate, endDate);

        LocalDate weekStart = LocalDate.now().with(java.time.DayOfWeek.MONDAY);
        LocalDate monthStart = LocalDate.now().withDayOfMonth(1);

        BigDecimal weekHours  = workLogRepository.sumHoursByUserAndDateRange(userId, weekStart, LocalDate.now());
        BigDecimal monthHours = workLogRepository.sumHoursByUserAndDateRange(userId, monthStart, LocalDate.now());

        // Per-project breakdown
        List<WorkLogDtos.WorkLogSummaryResponse.ProjectHourBreakdown> breakdown =
                workLogRepository.sumHoursByDayForUser(
                                userId, startDate != null ? startDate : monthStart, LocalDate.now())
                        .stream()
                        .map(row -> WorkLogDtos.WorkLogSummaryResponse.ProjectHourBreakdown.builder()
                                .hours(row[1] != null ? new BigDecimal(row[1].toString()) : BigDecimal.ZERO)
                                .build())
                        .toList();

        return WorkLogDtos.WorkLogSummaryResponse.builder()
                .userId(userId)
                .userName(user.getName())
                .totalHours(total != null ? total : BigDecimal.ZERO)
                .thisWeekHours(weekHours != null ? weekHours : BigDecimal.ZERO)
                .thisMonthHours(monthHours != null ? monthHours : BigDecimal.ZERO)
                .totalLogsCount(0)
                .projectBreakdown(breakdown)
                .build();
    }

    @Override
    @Transactional
    public WorkLogDtos.WorkLogResponse createWorkLog(WorkLogDtos.CreateWorkLogRequest req,
                                                      Long callerId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(callerId).orElseThrow();
        Task task = taskRepository.findByIdAndDeletedAtIsNull(req.getTaskId())
                .orElseThrow(() -> new ResourceNotFoundException("Task", req.getTaskId()));

        WorkLog log = WorkLog.builder()
                .user(user)
                .task(task)
                .project(task.getProject())   // denormalized from task
                .hours(req.getHours())
                .description(req.getDescription())
                .logDate(req.getLogDate())
                .build();

        workLogRepository.save(log);
        // DB trigger fn_sync_task_logged_hours fires automatically
        return toResponse(log);
    }

    @Override
    @Transactional
    public WorkLogDtos.WorkLogResponse updateWorkLog(Long id, WorkLogDtos.UpdateWorkLogRequest req,
                                                      Long callerId, boolean isManager) {
        WorkLog log = isManager
                ? workLogRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> new ResourceNotFoundException("WorkLog", id))
                : workLogRepository.findByIdAndUserIdAndDeletedAtIsNull(id, callerId)
                        .orElseThrow(() -> new ForbiddenException(
                                "You can only edit your own work logs"));

        if (req.getHours()       != null) log.setHours(req.getHours());
        if (req.getDescription() != null) log.setDescription(req.getDescription());
        if (req.getLogDate()     != null) log.setLogDate(req.getLogDate());

        workLogRepository.save(log);
        return toResponse(log);
    }

    @Override
    @Transactional
    public void deleteWorkLog(Long id, Long callerId, boolean isManager) {
        WorkLog log = isManager
                ? workLogRepository.findByIdAndDeletedAtIsNull(id)
                        .orElseThrow(() -> new ResourceNotFoundException("WorkLog", id))
                : workLogRepository.findByIdAndUserIdAndDeletedAtIsNull(id, callerId)
                        .orElseThrow(() -> new ForbiddenException(
                                "You can only delete your own work logs"));

        workLogRepository.softDeleteById(id, java.time.LocalDateTime.now());
    }

    private WorkLogDtos.WorkLogResponse toResponse(WorkLog wl) {
        return WorkLogDtos.WorkLogResponse.builder()
                .id(wl.getId())
                .userId(wl.getUser().getId())
                .userName(wl.getUser().getName())
                .userAvatar(wl.getUser().getAvatar())
                .taskId(wl.getTask().getId())
                .taskTitle(wl.getTask().getTitle())
                .projectId(wl.getProject().getId())
                .projectName(wl.getProject().getName())
                .hours(wl.getHours())
                .description(wl.getDescription())
                .logDate(wl.getLogDate())
                .createdAt(wl.getCreatedAt())
                .updatedAt(wl.getUpdatedAt())
                .build();
    }
}
