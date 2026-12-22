////package com.workanalytics.backend.entity;
////
////import com.workanalytics.backend.enums.PriorityLevel;
////import com.workanalytics.backend.enums.ProjectStatus;
////import jakarta.persistence.*;
////import lombok.*;
////import org.hibernate.annotations.CreationTimestamp;
////import org.hibernate.annotations.UpdateTimestamp;
////
////import java.math.BigDecimal;
////import java.time.LocalDate;
////import java.time.LocalDateTime;
////import java.util.ArrayList;
////import java.util.List;
////
/////**
//// * Maps to: projects table (V2 migration)
//// * progress, task_count, completed_task_count are maintained by DB triggers (V4).
//// */
////@Entity
////@Table(name = "projects")
////@Getter
////@Setter
////@NoArgsConstructor
////@AllArgsConstructor
////@Builder
////public class Project {
////
////    @Id
////    @GeneratedValue(strategy = GenerationType.IDENTITY)
////    private Long id;
////
////    @Column(name = "name", nullable = false, length = 255)
////    private String name;
////
////    @Column(name = "description", columnDefinition = "TEXT")
////    private String description;
////
////    // -------------------------------------------------------------------------
////    // State
////    // -------------------------------------------------------------------------
////
////    @Enumerated(EnumType.STRING)
////    @Builder.Default
////    @Column(name = "status", nullable = false, columnDefinition = "project_status")
////    private ProjectStatus status = ProjectStatus.TO_DO;
////
////    @Enumerated(EnumType.STRING)
////    @Builder.Default
////    @Column(name = "priority", nullable = false, columnDefinition = "priority_level")
////    private PriorityLevel priority = PriorityLevel.MEDIUM;
////
////    @Builder.Default
////    @Column(name = "is_archived", nullable = false)
////    private Boolean isArchived = false;
////
////    // -------------------------------------------------------------------------
////    // Ownership — RESTRICT so orphaned projects are never silently created
////    // -------------------------------------------------------------------------
////
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "manager_id", nullable = false)
////    private User manager;
////
////    // -------------------------------------------------------------------------
////    // Timeline
////    // -------------------------------------------------------------------------
////
////    @Column(name = "start_date")
////    private LocalDate startDate;
////
////    @Column(name = "end_date")
////    private LocalDate endDate;
////
////    @Column(name = "actual_start_date")
////    private LocalDate actualStartDate;
////
////    @Column(name = "actual_end_date")
////    private LocalDate actualEndDate;
////
////    // -------------------------------------------------------------------------
////    // Progress (auto-updated by DB trigger fn_sync_project_progress)
////    // -------------------------------------------------------------------------
////    @Builder.Default
////    @Column(name = "progress", nullable = false, precision = 5, scale = 2)
////    private BigDecimal progress = BigDecimal.ZERO;
////    @Builder.Default
////    @Column(name = "task_count", nullable = false)
////    private Integer taskCount = 0;
////    @Builder.Default
////    @Column(name = "completed_task_count", nullable = false)
////    private Integer completedTaskCount = 0;
////
////    // -------------------------------------------------------------------------
////    // Budget (Phase 2+)
////    // -------------------------------------------------------------------------
////    @Builder.Default
////    @Column(name = "budget", precision = 12, scale = 2)
////    private BigDecimal budget;
////    @Builder.Default
////    @Column(name = "spent_amount", nullable = false, precision = 12, scale = 2)
////    private BigDecimal spentAmount = BigDecimal.ZERO;
////
////    // -------------------------------------------------------------------------
////    // Cosmetics (frontend card display)
////    // -------------------------------------------------------------------------
////    @Builder.Default
////    @Column(name = "color", nullable = false, length = 7)
////    private String color = "#9b87f5";
////
////    @Column(name = "icon", length = 50)
////    private String icon;
////
////    // -------------------------------------------------------------------------
////    // Relationships (lazy — load only when needed)
////    // -------------------------------------------------------------------------
////
////    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
////    @Builder.Default
////    private List<ProjectMember> members = new ArrayList<>();
////
////    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
////    @Builder.Default
////    private List<Task> tasks = new ArrayList<>();
////
////    // -------------------------------------------------------------------------
////    // Audit
////    // -------------------------------------------------------------------------
////
////    @CreationTimestamp
////    @Column(name = "created_at", nullable = false, updatable = false)
////    private LocalDateTime createdAt;
////
////    @UpdateTimestamp
////    @Column(name = "updated_at", nullable = false)
////    private LocalDateTime updatedAt;
////
////    @Column(name = "deleted_at")
////    private LocalDateTime deletedAt;
////
////    // -------------------------------------------------------------------------
////    // Helpers
////    // -------------------------------------------------------------------------
////
////    public boolean isDeleted() {
////        return this.deletedAt != null;
////    }
////}
//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.PriorityLevel;
//import com.workanalytics.backend.enums.ProjectStatus;
//
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//
//@Entity
//@Table(name = "projects")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Project {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(name = "name", nullable = false, length = 255)
//    private String name;
//
//    @Column(name = "description", columnDefinition = "TEXT")
//    private String description;
//
//
//    @Builder.Default
//    @Enumerated(EnumType.STRING)
//    @Column(name = "status", nullable=false,columnDefinition = "project_status")
//    private ProjectStatus status = ProjectStatus.TO_DO;
//
//
//    @Builder.Default
//    @Enumerated(EnumType.STRING)
//    @Column(name = "priority", nullable = false, columnDefinition = "priority_level")
//    private PriorityLevel priority = PriorityLevel.MEDIUM;
//
//    @Builder.Default
//    @Column(name = "is_archived", nullable = false)
//    private Boolean isArchived = false;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "manager_id", nullable = false)
//    private User manager;
//
//    @Column(name = "start_date")
//    private LocalDate startDate;
//
//    @Column(name = "end_date")
//    private LocalDate endDate;
//
//    @Column(name = "actual_start_date")
//    private LocalDate actualStartDate;
//
//    @Column(name = "actual_end_date")
//    private LocalDate actualEndDate;
//
//    @Builder.Default
//    @Column(name = "progress", nullable = false, precision = 5, scale = 2)
//    private BigDecimal progress = BigDecimal.ZERO;
//
//    @Builder.Default
//    @Column(name = "task_count", nullable = false)
//    private Integer taskCount = 0;
//
//    @Builder.Default
//    @Column(name = "completed_task_count", nullable = false)
//    private Integer completedTaskCount = 0;
//
//    // nullable — NO @Builder.Default here (no initializing expression)
//    @Column(name = "budget", precision = 12, scale = 2)
//    private BigDecimal budget;
//
//    @Builder.Default
//    @Column(name = "spent_amount", nullable = false, precision = 12, scale = 2)
//    private BigDecimal spentAmount = BigDecimal.ZERO;
//
//    @Builder.Default
//    @Column(name = "color", nullable = false, length = 7)
//    private String color = "#9b87f5";
//
//    @Column(name = "icon", length = 50)
//    private String icon;
//
//    @Builder.Default
//    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<ProjectMember> members = new ArrayList<>();
//
//    @Builder.Default
//    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
//    private List<Task> tasks = new ArrayList<>();
//
//    // Hibernate-managed timestamps — NEVER add @Builder.Default here
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//
//    @UpdateTimestamp
//    @Column(name = "updated_at", nullable = false)
//    private LocalDateTime updatedAt;
//
//    @Column(name = "deleted_at")
//    private LocalDateTime deletedAt;
//
//    public boolean isDeleted() {
//        return this.deletedAt != null;
//    }
//}

package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.ProjectStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Maps to: projects table (V2 migration)
 * progress, task_count, completed_task_count are maintained by DB triggers (V4).
 */
@Entity
@Table(name = "projects")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Project {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // -------------------------------------------------------------------------
    // State
    // -------------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ProjectStatus status = ProjectStatus.TO_DO;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private PriorityLevel priority = PriorityLevel.MEDIUM;

    @Column(name = "is_archived", nullable = false)
    private Boolean isArchived = false;

    // -------------------------------------------------------------------------
    // Ownership — RESTRICT so orphaned projects are never silently created
    // -------------------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manager_id", nullable = false)
    private User manager;

    // -------------------------------------------------------------------------
    // Timeline
    // -------------------------------------------------------------------------

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "actual_start_date")
    private LocalDate actualStartDate;

    @Column(name = "actual_end_date")
    private LocalDate actualEndDate;

    // -------------------------------------------------------------------------
    // Progress (auto-updated by DB trigger fn_sync_project_progress)
    // -------------------------------------------------------------------------

    @Column(name = "progress", nullable = false, precision = 5, scale = 2)
    private BigDecimal progress = BigDecimal.ZERO;

    @Column(name = "task_count", nullable = false)
    private Integer taskCount = 0;

    @Column(name = "completed_task_count", nullable = false)
    private Integer completedTaskCount = 0;

    // -------------------------------------------------------------------------
    // Budget (Phase 2+)
    // -------------------------------------------------------------------------

    @Column(name = "budget", precision = 12, scale = 2)
    private BigDecimal budget;

    @Column(name = "spent_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal spentAmount = BigDecimal.ZERO;

    // -------------------------------------------------------------------------
    // Cosmetics (frontend card display)
    // -------------------------------------------------------------------------

    @Column(name = "color", nullable = false, length = 7)
    private String color = "#9b87f5";

    @Column(name = "icon", length = 50)
    private String icon;

    // -------------------------------------------------------------------------
    // Relationships (lazy — load only when needed)
    // -------------------------------------------------------------------------

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<ProjectMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "project", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Task> tasks = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Audit
    // -------------------------------------------------------------------------

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    public boolean isDeleted() {
        return this.deletedAt != null;
    }
}