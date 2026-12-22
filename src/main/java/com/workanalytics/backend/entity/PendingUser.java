//package com.workanalytics.backend.entity;
//
//import com.workanalytics.backend.enums.UserRole;
//import jakarta.persistence.*;
//import lombok.*;
//import org.hibernate.annotations.CreationTimestamp;
//
//import java.time.LocalDateTime;
//
///**
// * Maps to: pending_users table (V1 migration)
// * Holds registration requests awaiting ADMIN/MANAGER approval.
// * On approval → row copied to users table then deleted here.
// * On rejection → row deleted.
// */
//@Entity
//@Table(name = "pending_users")
//@Getter
//@Setter
//@NoArgsConstructor
//@AllArgsConstructor
//@Builder
//public class PendingUser {
//
//    @Id
//    @GeneratedValue(strategy = GenerationType.IDENTITY)
//    private Long id;
//
//    @Column(name = "name", nullable = false, length = 255)
//    private String name;
//
//    @Column(name = "email", nullable = false, unique = true, length = 255)
//    private String email;
//
//    @Column(name = "password_hash", nullable = false, length = 255)
//    private String passwordHash;
//
//    @Column(name = "phone", length = 20)
//    private String phone;
//
//    @Enumerated(EnumType.STRING)
//    @Builder.Default
//    @Column(name = "requested_role", nullable = false, columnDefinition = "user_role")
//    private UserRole requestedRole = UserRole.EMPLOYEE;
//
//    @Column(name = "department", length = 100)
//    private String department;
//
//    @Column(name = "designation", length = 100)
//    private String designation;
//
//    @Column(name = "request_date", nullable = false)
//    private LocalDateTime requestDate;
//
//    @CreationTimestamp
//    @Column(name = "created_at", nullable = false, updatable = false)
//    private LocalDateTime createdAt;
//}

package com.workanalytics.backend.entity;

import com.workanalytics.backend.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * Maps to: pending_users table (V1 migration)
 * Holds registration requests awaiting ADMIN/MANAGER approval.
 * On approval → row copied to users table then deleted here.
 * On rejection → row deleted.
 */
@Entity
@Table(name = "pending_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PendingUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Column(name = "email", nullable = false, unique = true, length = 255)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;

    @Column(name = "phone", length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "requested_role", nullable = false)
    private UserRole requestedRole = UserRole.EMPLOYEE;

    @Column(name = "department", length = 100)
    private String department;

    @Column(name = "designation", length = 100)
    private String designation;

    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}