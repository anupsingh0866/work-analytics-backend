package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.worklog.WorkLogDtos;

import java.time.LocalDate;

public interface WorkLogService {

    PageResponse<WorkLogDtos.WorkLogResponse> getWorkLogs(
            Long userId, Long projectId, Long taskId,
            LocalDate startDate, LocalDate endDate, int page, int limit);

    WorkLogDtos.WorkLogSummaryResponse getSummary(Long userId,
                                                   LocalDate startDate, LocalDate endDate);

    WorkLogDtos.WorkLogResponse createWorkLog(WorkLogDtos.CreateWorkLogRequest req, Long callerId);

    WorkLogDtos.WorkLogResponse updateWorkLog(Long id, WorkLogDtos.UpdateWorkLogRequest req,
                                               Long callerId, boolean isManager);

    void deleteWorkLog(Long id, Long callerId, boolean isManager);
}
