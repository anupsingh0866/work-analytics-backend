//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.DefaultViewType;
//import com.workanalytics.backend.enums.ThemeType;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.time.LocalDateTime;
//
//@Entity
//@Table(name = "user_settings")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class UserSettings {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @OneToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false, unique = true)
//    private User user;
//
//    @Builder.Default
//    @Enumerated(EnumType.STRING)
//    @Column(name = "theme", nullable = false, columnDefinition = "theme_type")
//    private ThemeType theme = ThemeType.DARK;
//
//    @Builder.Default
//    @Column(name = "language", nullable = false, length = 10)
//    private String language = "en";
//
//    @Builder.Default
//    @Column(name = "timezone", nullable = false, length = 50)
//    private String timezone = "UTC";
//
//    @Builder.Default
//    @Column(name = "email_notifications", nullable = false)
//    private Boolean emailNotifications = true;
//
//    @Builder.Default
//    @Column(name = "push_notifications", nullable = false)
//    private Boolean pushNotifications = true;
//
//    @Builder.Default
//    @Column(name = "task_reminders", nullable = false)
//    private Boolean taskReminders = true;
//
//    @Builder.Default
//    @Column(name = "weekly_report", nullable = false)
//    private Boolean weeklyReport = true;
//
//    @Builder.Default
//    @Column(name = "mention_notifications", nullable = false)
//    private Boolean mentionNotifications = true;
//
//    @Builder.Default
//    @Column(name = "show_email", nullable = false)
//    private Boolean showEmail = true;
//
//    @Builder.Default
//    @Column(name = "show_phone", nullable = false)
//    private Boolean showPhone = false;
//
//    @Builder.Default
//    @Column(name = "show_activity", nullable = false)
//    private Boolean showActivity = true;
//
//    @Builder.Default
//    @Column(name = "tasks_per_page", nullable = false)
//    private Integer tasksPerPage = 20;
//
//    @Builder.Default
//    @Enumerated(EnumType.STRING)
//    @Column(name = "default_task_view", nullable = false, columnDefinition = "default_view_type")
//    private DefaultViewType defaultTaskView = DefaultViewType.LIST;
//
//    @Builder.Default
//    @Column(name = "auto_assign_tasks", nullable = false)
//    private Boolean autoAssignTasks = false;
//
//    @Builder.Default
//    @Column(name = "show_completed_tasks", nullable = false)
//    private Boolean showCompletedTasks = true;
//
//    // Hibernate-managed timestamps — NEVER add @Builder.Default here
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//
//    @UpdateTimestamp
//    @Column(name = "updated_at", nullable = false)
//    private LocalDateTime updatedAt;
//}

package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.DefaultViewType;
import com.workanalytics.backend.enums.ThemeType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to: user_settings table (V5 migration)
 *
 * One row per user (UNIQUE on user_id).
 * Auto-created with defaults when a user is approved/registered.
 * Never deleted independently — cascades when user is deleted.
 */
@Entity
@Table(name = "user_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserSettings {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    // -------------------------------------------------------------------------
    // Appearance
    // -------------------------------------------------------------------------
    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "theme", nullable = false)
    private ThemeType theme = ThemeType.DARK;

    @Builder.Default
    @Column(name = "language", nullable = false, length = 10)
    private String language = "en";


    @Builder.Default
    @Column(name = "timezone", nullable = false, length = 50)
    private String timezone = "UTC";

    // -------------------------------------------------------------------------
    // Notification Preferences

    @Builder.Default
    @Column(name = "email_notifications", nullable = false)
    private Boolean emailNotifications = true;

    @Builder.Default
    @Column(name = "push_notifications", nullable = false)
    private Boolean pushNotifications = true;


    @Builder.Default
    @Column(name = "task_reminders", nullable = false)
    private Boolean taskReminders = true;


    @Builder.Default
    @Column(name = "weekly_report", nullable = false)
    private Boolean weeklyReport = true;


    @Builder.Default
    @Column(name = "mention_notifications", nullable = false)
    private Boolean mentionNotifications = true;

    // -------------------------------------------------------------------------
    // Privacy
    // -------------------------------------------------------------------------


    @Builder.Default
    @Column(name = "show_email", nullable = false)
    private Boolean showEmail = true;

    @Builder.Default
    @Column(name = "show_phone", nullable = false)
    private Boolean showPhone = false;


    @Builder.Default
    @Column(name = "show_activity", nullable = false)
    private Boolean showActivity = true;

    // -------------------------------------------------------------------------
    // Task View Preferences
    // -------------------------------------------------------------------------


    @Builder.Default
    @Column(name = "tasks_per_page", nullable = false)
    private Integer tasksPerPage = 20;


    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "default_task_view", nullable = false)
    private DefaultViewType defaultTaskView = DefaultViewType.LIST;

    @Column(name = "auto_assign_tasks", nullable = false)
    @Builder.Default
    private Boolean autoAssignTasks = false;

    @Column(name = "show_completed_tasks", nullable = false)
    @Builder.Default
    private Boolean showCompletedTasks = true;

    // -------------------------------------------------------------------------
    // Audit
    // -------------------------------------------------------------------------


    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;


    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}