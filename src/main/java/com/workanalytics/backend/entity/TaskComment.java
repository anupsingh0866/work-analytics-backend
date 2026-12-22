////package com.workanalytics.backend.entity;
////
////import jakarta.persistence.*;
////import lombok.*;
////import org.hibernate.annotations.CreationTimestamp;
////import org.hibernate.annotations.UpdateTimestamp;
////
////import org.hibernate.annotations.JdbcTypeCode;
////import org.hibernate.type.SqlTypes;
////
////import java.time.LocalDateTime;
////import java.util.ArrayList;
////import java.util.List;
////
/////**
//// * Maps to: task_comments table (V3 migration)
//// *
//// * Supports nested replies via parent_comment_id (self-referencing).
//// * mentions: array of users.id that were @mentioned → fires MENTION notifications.
//// * Soft-deleted comments show a "deleted comment" placeholder in the UI.
//// */
////@Entity
////@Table(name = "task_comments")
////@Getter
////@Setter
////@NoArgsConstructor
////@AllArgsConstructor
////@Builder
////public class TaskComment {
////
////    @Id
////    @GeneratedValue(strategy = GenerationType.IDENTITY)
////    private Long id;
////
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "task_id", nullable = false)
////    private Task task;
////
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "user_id", nullable = false)
////    private User user;
////
////    // Self-referencing for nested replies
////    @ManyToOne(fetch = FetchType.LAZY)
////    @JoinColumn(name = "parent_comment_id")
////    private TaskComment parentComment;
////
////    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
////    @Builder.Default
////    private List<TaskComment> replies = new ArrayList<>();
////
////    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
////    private String comment;
////
////    /**
////     * PostgreSQL integer[] stored as JSON array.
////     * Stores user IDs mentioned via @username in the comment text.
////     * Service layer reads this after save to fire MENTION notifications.
////     * Using List<Integer> for consistency with DTOs — no manual mapping needed.
////     */
////    @JdbcTypeCode(SqlTypes.JSON)
////    @Column(name = "mentions", columnDefinition = "integer[]")
////    @Builder.Default
////    private List<Integer> mentions = new ArrayList<>();
////
////    @Column(name = "is_edited", nullable = false)
////    @Builder.Default
////    private Boolean isEdited = false;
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
////    public boolean isReply() {
////        return this.parentComment != null;
////    }
////}
//
//package com.workanalytics.backend.entity;
//
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//import org.hibernate.annotations.UpdateTimestamp;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;
//
//@Entity
//@Table(name = "task_comments")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class TaskComment {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "task_id", nullable = false)
//    private Task task;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "parent_comment_id")
//    private TaskComment parentComment;
//
//    @Builder.Default
//    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
//    private List<TaskComment> replies = new ArrayList<>();
//
//    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
//    private String comment;
//
//    /**
//     * Stored as TEXT (comma-separated user IDs) to avoid integer[] vs jsonb conflict.
//     * Service layer converts List<Integer> <-> String.
//     * e.g. "1,2,3" or "" for empty
//     */
//    @Builder.Default
//    @Column(name = "mentions", columnDefinition = "TEXT")
//    private String mentionsRaw = "";
//
//    @Transient
//    public List<Integer> getMentions() {
//        if (mentionsRaw == null || mentionsRaw.isBlank()) return new ArrayList<>();
//        List<Integer> list = new ArrayList<>();
//        for (String s : mentionsRaw.split(",")) {
//            try { list.add(Integer.parseInt(s.trim())); } catch (NumberFormatException ignored) {}
//        }
//        return list;
//    }
//
//    @Transient
//    public void setMentions(List<Integer> mentions) {
//        if (mentions == null || mentions.isEmpty()) {
//            this.mentionsRaw = "";
//        } else {
//            this.mentionsRaw = mentions.stream()
//                    .map(String::valueOf)
//                    .reduce((a, b) -> a + "," + b)
//                    .orElse("");
//        }
//    }
//
//    @Column(name = "is_edited", nullable = false)
//    private Boolean isEdited = false;
//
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
//
//    public boolean isReply() {
//        return this.parentComment != null;
//    }
//}

package com.workanalytics.backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Maps to: task_comments table (V3 migration)
 * Mentions: Many-to-Many with users through task_comment_mentions (V11)
 */
@Entity
@Table(name = "task_comments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaskComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_comment_id")
    private TaskComment parentComment;

    @Builder.Default
    @OneToMany(mappedBy = "parentComment", cascade = CascadeType.ALL)
    private List<TaskComment> replies = new ArrayList<>();

    @Column(name = "comment", nullable = false, columnDefinition = "TEXT")
    private String comment;

    /**
     * Users mentioned in this comment via @username.
     * Stored in task_comment_mentions junction table.
     * On save: service resolves List<Long> userIds → User entities.
     * On read: returns full User objects so frontend gets id + name + avatar.
     */
    @Builder.Default
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "task_comment_mentions",
            joinColumns        = @JoinColumn(name = "comment_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> mentions = new HashSet<>();

    @Column(name = "is_edited", nullable = false)
    private Boolean isEdited = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    public boolean isReply() {
        return this.parentComment != null;
    }
}