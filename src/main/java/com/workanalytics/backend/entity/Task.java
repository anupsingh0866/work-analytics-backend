////package com.workanalytics.backend.entity;
////
////import com.workanalytics.backend.enums.PriorityLevel;
////import com.workanalytics.backend.enums.TaskStatus;
////import com.workanalytics.backend.enums.TaskType;
////import jakarta.persistence.*;
////import lombok.*;
////import org.hibernate.annotations.CreationTimestamp;
////import org.hibernate.annotations.UpdateTimestamp;
////
////import java.math.BigDecimal;
////import java.time.LocalDate;
////import java.time.LocalDateTime;
////import java.util.ArrayList;
////import java.util.HashSet;
////import java.util.List;
////import java.util.Set;
////
/////**
//// * Maps to: tasks table (V3 migration)
//// *
//// * Key design points:
//// *  - All tasks must belong to a project (project_id NOT NULL)
//// *  - Subtasks: parent_task_id NOT NULL, type = SUB_TASK (enforced at service layer)
//// *  - assigned_to NULL = unassigned
//// *  - logged_hours: maintained by DB trigger fn_sync_task_logged_hours (V4)
//// *  - completed_date: set/cleared by DB trigger fn_task_completed_date (V4)
//// *  - sprint_id: reserved column for Phase 2 sprint management
//// */
////@Entity
////@Table(name = "tasks")
////@Getter
////@Setter
////@NoArgsConstructor
////@AllArgsConstructor
////@Builder
////public class Task {
////
////    @Id
////    @GeneratedValue(strategy = GenerationType.IDENTITY)
////    private Long id;
////
////    @Column(name = "title", nullable = false, length = 500)
////    private String title;
////
////    @Column(name = "description", columnDefinition = "TEXT")
////    private String description;
////
////    // -------------------------------------------------------------------------
////    // Classification
////    // -------------------------------------------------------------------------
////
////    @Enumerated(EnumType.STRING)
////    @Builder.Default
////    @Column(name = "type", nullable = false, columnDefinition = "task_type")
////    private TaskType type = TaskType.TASK;
////
////    @Enumerated(EnumType.STRING)
////    @Builder.Default
////    @Column(name = "status", nullable = false, columnDefinition = "task_status")
////    private TaskStatus status = TaskStatus.TO_DO;
////
////    @Enumerated(EnumType.STRING)
////    @Builder.Default
////    @Column(name = "priority", nullable = false, columnDefinition = "priority_level")
////    private PriorityLevel priority = PriorityLevel.MEDIUM;
////
////    // -------------------------------------------------------------------------
////    // Relationships
////    // -------------------------------------------------------------------------
////
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "project_id", nullable = false)
////    private Project project;
////
////    // Self-referencing for subtask hierarchy
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "parent_task_id")
////    private Task parentTask;
////    @Builder.Default
////    @OneToMany(mappedBy = "parentTask", cascade = CascadeType.ALL)
////
////    private List<Task> subtasks = new ArrayList<>();
////
////    // -------------------------------------------------------------------------
////    // Assignment
////    // -------------------------------------------------------------------------
////
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "assigned_to")
////    private User assignedTo;          // nullable — unassigned task
////
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "assigned_by", nullable = false)
////    private User assignedBy;
////
////    // -------------------------------------------------------------------------
////    // Estimation & Tracking
////    // -------------------------------------------------------------------------
////    @Builder.Default
////    @Column(name = "estimated_hours", precision = 8, scale = 2)
////    private BigDecimal estimatedHours;
////
////    // Maintained by DB trigger fn_sync_task_logged_hours — do NOT update manually
////    @Builder.Default
////    @Column(name = "logged_hours", nullable = false, precision = 8, scale = 2)
////    private BigDecimal loggedHours = BigDecimal.ZERO;
////
////    @Builder.Default
////    @Column(name = "progress", nullable = false, precision = 5, scale = 2)
////    private BigDecimal progress = BigDecimal.ZERO;
////
////    // -------------------------------------------------------------------------
////    // Timeline
////    // -------------------------------------------------------------------------
////
////    @Column(name = "start_date")
////    private LocalDate startDate;
////
////    @Column(name = "due_date")
////    private LocalDate dueDate;
////
////    // Set/cleared by DB trigger fn_task_completed_date — do NOT update manually
////    @Column(name = "completed_date")
////    private LocalDateTime completedDate;
////
////    // -------------------------------------------------------------------------
////    // Agile fields (Phase 2)
////    // -------------------------------------------------------------------------
////
////    @Column(name = "story_points")
////    private Integer storyPoints;
////
////    @Builder.Default
////    @Column(name = "sprint_id")
////    private Integer sprintId;   // No FK yet — Phase 2 sprints table
////
////    // -------------------------------------------------------------------------
////    // Blocking
////    // -------------------------------------------------------------------------
////    @Builder.Default
////    @Column(name = "is_blocked", nullable = false)
////    private Boolean isBlocked = false;
////
////    @Builder.Default
////    @Column(name = "blocked_reason", columnDefinition = "TEXT")
////    private String blockedReason;
////
////    // -------------------------------------------------------------------------
////    // Ordering (Kanban column sort order)
////    // -------------------------------------------------------------------------
////    @Builder.Default
////    @Column(name = "order_index", nullable = false)
////    private Integer orderIndex = 0;
////
////    // -------------------------------------------------------------------------
////    // Tags (Many-to-Many through task_tags)
////    // -------------------------------------------------------------------------
////
////    @ManyToMany
////    @JoinTable(
////        name = "task_tags",
////        joinColumns = @JoinColumn(name = "task_id"),
////        inverseJoinColumns = @JoinColumn(name = "tag_id")
////    )
////    @Builder.Default
////    private Set<Tag> tags = new HashSet<>();
////
////    // -------------------------------------------------------------------------
////    // Watchers (Many-to-Many through task_watchers)
////    // -------------------------------------------------------------------------
////
////    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
////    @Builder.Default
////    private List<TaskWatcher> watchers = new ArrayList<>();
////
////    // -------------------------------------------------------------------------
////    // Comments & Attachments
////    // -------------------------------------------------------------------------
////
////    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
////    @Builder.Default
////    private List<TaskComment> comments = new ArrayList<>();
////
////    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
////    @Builder.Default
////    private List<TaskAttachment> attachments = new ArrayList<>();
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
////
////    public boolean isSubtask() {
////        return this.parentTask != null;
////    }
////
////    public boolean isDone() {
////        return TaskStatus.DONE.equals(this.status);
////    }
////}
//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.PriorityLevel;
//import com.workanalytics.backend.enums.TaskStatus;
//import com.workanalytics.backend.enums.TaskType;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//@Entity
//@Table(name = "tasks")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class Task {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(name = "title", nullable = false, length = 500)
//    private String title;
//
//    @Column(name = "description", columnDefinition = "TEXT")
//    private String description;
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    @Column(name = "type", nullable = false, columnDefinition = "task_type")
//    private TaskType type = TaskType.TASK;
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    @Column(name = "status", nullable = false, columnDefinition = "task_status")
//    private TaskStatus status = TaskStatus.TO_DO;
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    @Column(name = "priority", nullable = false, columnDefinition = "priority_level")
//    private PriorityLevel priority = PriorityLevel.MEDIUM;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "project_id", nullable = false)
//    private Project project;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "parent_task_id")
//    private Task parentTask;
//
//    @Builder.Default
//    @OneToMany(mappedBy = "parentTask", cascade = CascadeType.ALL)
//    private List<Task> subtasks = new ArrayList<>();
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "assigned_to")
//    private User assignedTo;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "assigned_by", nullable = false)
//    private User assignedBy;
//
//    // nullable — NO @Builder.Default (no initializing expression)
//    @Column(name = "estimated_hours", precision = 8, scale = 2)
//    private BigDecimal estimatedHours;
//
//    @Builder.Default
//    @Column(name = "logged_hours", nullable = false, precision = 8, scale = 2)
//    private BigDecimal loggedHours = BigDecimal.ZERO;
//
//    @Builder.Default
//    @Column(name = "progress", nullable = false, precision = 5, scale = 2)
//    private BigDecimal progress = BigDecimal.ZERO;
//
//    @Column(name = "start_date")
//    private LocalDate startDate;
//
//    @Column(name = "due_date")
//    private LocalDate dueDate;
//
//    @Column(name = "completed_date")
//    private LocalDateTime completedDate;
//
//    // nullable — NO @Builder.Default
//    @Column(name = "story_points")
//    private Integer storyPoints;
//
//    // nullable — NO @Builder.Default
//    @Column(name = "sprint_id")
//    private Integer sprintId;
//
//    @Builder.Default
//    @Column(name = "is_blocked", nullable = false)
//    private Boolean isBlocked = false;
//
//    // nullable — NO @Builder.Default
//    @Column(name = "blocked_reason", columnDefinition = "TEXT")
//    private String blockedReason;
//
//    @Builder.Default
//    @Column(name = "order_index", nullable = false)
//    private Integer orderIndex = 0;
//
//    @Builder.Default
//    @ManyToMany
//    @JoinTable(
//            name = "task_tags",
//            joinColumns = @JoinColumn(name = "task_id"),
//            inverseJoinColumns = @JoinColumn(name = "tag_id")
//    )
//    private Set<Tag> tags = new HashSet<>();
//
//    @Builder.Default
//    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<TaskWatcher> watchers = new ArrayList<>();
//
//    @Builder.Default
//    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
//    private List<TaskComment> comments = new ArrayList<>();
//
//    @Builder.Default
//    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
//    private List<TaskAttachment> attachments = new ArrayList<>();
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
//    public boolean isDeleted() { return this.deletedAt != null; }
//    public boolean isSubtask() { return this.parentTask != null; }
//    public boolean isDone() { return TaskStatus.DONE.equals(this.status); }
//}

package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.PriorityLevel;
import com.workanalytics.backend.enums.TaskStatus;
import com.workanalytics.backend.enums.TaskType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Maps to: tasks table (V3 migration)
 *
 * Key design points:
 *  - All tasks must belong to a project (project_id NOT NULL)
 *  - Subtasks: parent_task_id NOT NULL, type = SUB_TASK (enforced at service layer)
 *  - assigned_to NULL = unassigned
 *  - logged_hours: maintained by DB trigger fn_sync_task_logged_hours (V4)
 *  - completed_date: set/cleared by DB trigger fn_task_completed_date (V4)
 *  - sprint_id: reserved column for Phase 2 sprint management
 */
@Entity
@Table(name = "tasks")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false, length = 500)
    private String title;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    // -------------------------------------------------------------------------
    // Classification
    // -------------------------------------------------------------------------

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private TaskType type = TaskType.TASK;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private TaskStatus status = TaskStatus.TO_DO;

    @Enumerated(EnumType.STRING)
    @Column(name = "priority", nullable = false)
    private PriorityLevel priority = PriorityLevel.MEDIUM;

    // -------------------------------------------------------------------------
    // Relationships
    // -------------------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    // Self-referencing for subtask hierarchy
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_task_id")
    private Task parentTask;

    @OneToMany(mappedBy = "parentTask", cascade = CascadeType.ALL)
    @Builder.Default
    private List<Task> subtasks = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Assignment
    // -------------------------------------------------------------------------

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_to")
    private User assignedTo;          // nullable — unassigned task

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_by", nullable = false)
    private User assignedBy;

    // -------------------------------------------------------------------------
    // Estimation & Tracking
    // -------------------------------------------------------------------------

    @Column(name = "estimated_hours", precision = 8, scale = 2)
    private BigDecimal estimatedHours;

    // Maintained by DB trigger fn_sync_task_logged_hours — do NOT update manually
    @Column(name = "logged_hours", nullable = false, precision = 8, scale = 2)
    @Builder.Default
    private BigDecimal loggedHours = BigDecimal.ZERO;

    @Column(name = "progress", nullable = false, precision = 5, scale = 2)
    private BigDecimal progress = BigDecimal.ZERO;

    // -------------------------------------------------------------------------
    // Timeline
    // -------------------------------------------------------------------------

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    // Set/cleared by DB trigger fn_task_completed_date — do NOT update manually
    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    // -------------------------------------------------------------------------
    // Agile fields (Phase 2)
    // -------------------------------------------------------------------------

    @Column(name = "story_points")
    private Integer storyPoints;

    @Column(name = "sprint_id")
    private Integer sprintId;   // No FK yet — Phase 2 sprints table

    // -------------------------------------------------------------------------
    // Blocking
    // -------------------------------------------------------------------------

    @Column(name = "is_blocked", nullable = false)
    private Boolean isBlocked = false;

    @Column(name = "blocked_reason", columnDefinition = "TEXT")
    private String blockedReason;

    // -------------------------------------------------------------------------
    // Ordering (Kanban column sort order)
    // -------------------------------------------------------------------------

    @Column(name = "order_index", nullable = false)
    private Integer orderIndex = 0;

    // -------------------------------------------------------------------------
    // Tags (Many-to-Many through task_tags)
    // -------------------------------------------------------------------------

    @ManyToMany
    @JoinTable(
            name = "task_tags",
            joinColumns = @JoinColumn(name = "task_id"),
            inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    @Builder.Default
    private Set<Tag> tags = new HashSet<>();

    // -------------------------------------------------------------------------
    // Watchers (Many-to-Many through task_watchers)
    // -------------------------------------------------------------------------

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TaskWatcher> watchers = new ArrayList<>();

    // -------------------------------------------------------------------------
    // Comments & Attachments
    // -------------------------------------------------------------------------

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL)
    @Builder.Default
    private List<TaskComment> comments = new ArrayList<>();

    @OneToMany(mappedBy = "task", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<TaskAttachment> attachments = new ArrayList<>();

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

    public boolean isSubtask() {
        return this.parentTask != null;
    }

    public boolean isDone() {
        return TaskStatus.DONE.equals(this.status);
    }
}