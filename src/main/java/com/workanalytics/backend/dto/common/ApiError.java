package com.workanalytics.backend.dto.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Error payload nested inside ApiResponse when success=false.
 * details: field-level validation errors (422 responses).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    private String code;        // e.g. VALIDATION_ERROR, NOT_FOUND, UNAUTHORIZED
    private String message;     // human-readable summary
    private List<FieldError> details;  // per-field validation errors

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        private String field;
        private String message;
    }
}