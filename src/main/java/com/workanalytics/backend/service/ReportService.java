package com.workanalytics.backend.service;

import java.time.LocalDate;
import java.util.Map;

public interface ReportService {

    Map<String, Object> generateTaskReport(Map<String, Object> req, Long callerId);

    Map<String, Object> generatePerformanceReport(Map<String, Object> req, Long callerId);

    Map<String, Object> generateTimesheet(Map<String, Object> req,
                                           Long callerId, boolean isManager);

    byte[] exportData(String type, String format, Long projectId, Long userId,
                      LocalDate startDate, LocalDate endDate,
                      Long callerId, boolean isManager);
}
