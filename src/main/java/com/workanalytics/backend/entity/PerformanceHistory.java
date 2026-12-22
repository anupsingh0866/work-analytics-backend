package com.workanalytics.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "performance_history",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_perf_history",
                columnNames = {"user_id", "period_type", "period_date"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "period_type", nullable = false, length = 20)
    private String periodType;

    @Column(name = "period_date", nullable = false)
    private LocalDate periodDate;

    @Builder.Default
    @Column(name = "performance_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal performanceScore = BigDecimal.ZERO;

    @Builder.Default
    @Column(name = "tasks_completed", nullable = false)
    private Integer tasksCompleted = 0;

    @Builder.Default
    @Column(name = "tasks_total", nullable = false)
    private Integer tasksTotal = 0;

    // Hibernate-managed — NEVER add @Builder.Default here
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}