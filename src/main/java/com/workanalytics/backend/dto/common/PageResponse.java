package com.workanalytics.backend.dto.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * Pagination wrapper for all list responses.
 * Wraps Spring's Page<T> into the API spec shape:
 * {
 *   "items": [...],
 *   "pagination": {
 *     "total": 50, "page": 1, "limit": 10, "totalPages": 5
 *   }
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PageResponse<T> {

    private List<T> items;
    private PaginationMeta pagination;

    public static <T> PageResponse<T> of(Page<T> page) {
        return PageResponse.<T>builder()
                .items(page.getContent())
                .pagination(PaginationMeta.builder()
                        .total(page.getTotalElements())
                        .page(page.getNumber() + 1)   // 1-based for API
                        .limit(page.getSize())
                        .totalPages(page.getTotalPages())
                        .build())
                .build();
    }

    public static <T> PageResponse<T> of(List<T> items, long total, int page, int limit) {
        int totalPages = limit > 0 ? (int) Math.ceil((double) total / limit) : 1;
        return PageResponse.<T>builder()
                .items(items)
                .pagination(PaginationMeta.builder()
                        .total(total)
                        .page(page)
                        .limit(limit)
                        .totalPages(totalPages)
                        .build())
                .build();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PaginationMeta {
        private long total;
        private int page;
        private int limit;
        private int totalPages;
    }
}