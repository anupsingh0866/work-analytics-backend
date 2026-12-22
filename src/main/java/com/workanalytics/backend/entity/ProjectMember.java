//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.ProjectMemberRole;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//
//import java.time.LocalDateTime;
//
///**
// * Maps to: project_members table (V2 migration)
// * Junction table: projects ↔ users with a role.
// * OWNER row is auto-inserted when a project is created (manager becomes OWNER).
// */
//@Entity
//@Table(
//    name = "project_members",
//    uniqueConstraints = @UniqueConstraint(
//        name = "uq_project_member",
//        columnNames = {"project_id", "user_id"}
//    )
//)
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class ProjectMember {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "project_id", nullable = false)
//    private Project project;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    @Column(name = "role", nullable = false, columnDefinition = "project_member_role")
//    private ProjectMemberRole role = ProjectMemberRole.MEMBER;
//
//    @Column(name = "joined_at", nullable = false)
//    private LocalDateTime joinedAt;
//
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//
//    @PrePersist
//    public void prePersist() {
//        if (this.joinedAt == null) {
//            this.joinedAt = LocalDateTime.now();
//        }
//    }
//}
package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.ProjectMemberRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to: project_members table (V2 migration)
 * Junction table: projects ↔ users with a role.
 * OWNER row is auto-inserted when a project is created (manager becomes OWNER).
 */
@Entity
@Table(
        name = "project_members",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_project_member",
                columnNames = {"project_id", "user_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private ProjectMemberRole role = ProjectMemberRole.MEMBER;

    @Column(name = "joined_at", nullable = false)
    private LocalDateTime joinedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (this.joinedAt == null) {
            this.joinedAt = LocalDateTime.now();
        }
    }
}