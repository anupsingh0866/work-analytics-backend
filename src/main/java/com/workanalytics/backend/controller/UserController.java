package com.workanalytics.backend.controller;

import com.workanalytics.backend.dto.common.ApiResponse;
import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.user.UserDtos;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;
import com.workanalytics.backend.security.SecurityUtil;
import com.workanalytics.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * GET    /api/v1/users                         — list all users (manager/admin only)
 * GET    /api/v1/users/{id}                    — get user by ID
 * POST   /api/v1/users                         — create user directly (manager/admin)
 * PUT    /api/v1/users/{id}                    — update user details
 * DELETE /api/v1/users/{id}                    — soft delete user
 * PATCH  /api/v1/users/{id}/status             — activate / deactivate
 * PATCH  /api/v1/users/{id}/role               — change role
 *
 * GET    /api/v1/users/pending                 — list pending registration requests
 * POST   /api/v1/users/pending/{id}/approve    — approve a pending user
 * DELETE /api/v1/users/pending/{id}/reject     — reject a pending user
 *
 * GET    /api/v1/users/managers                — list all active managers (dropdown)
 * GET    /api/v1/users/employees               — list all active employees (dropdown)
 */
@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService    userService;
    private final SecurityUtil   securityUtil;

    // -------------------------------------------------------------------------
    // Dropdowns (must be before /{id} to avoid path conflict)
    // -------------------------------------------------------------------------

    @GetMapping("/managers")
    public ResponseEntity<ApiResponse<List<UserDtos.UserSummaryResponse>>> getAllManagers(
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllActiveManagers()));
    }

    @GetMapping("/employees")
    public ResponseEntity<ApiResponse<List<UserDtos.UserSummaryResponse>>> getAllEmployees(
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        return ResponseEntity.ok(ApiResponse.ok(userService.getAllActiveEmployees()));
    }

    // -------------------------------------------------------------------------
    // Pending users (User Management screen — Approve New Users section)
    // -------------------------------------------------------------------------

    @GetMapping("/pending")
    public ResponseEntity<ApiResponse<List<UserDtos.PendingUserResponse>>> getPendingUsers(
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        return ResponseEntity.ok(ApiResponse.ok(userService.getPendingUsers()));
    }

    @PostMapping("/pending/{id}/approve")
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> approvePendingUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDtos.ApprovePendingUserRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long approverId = securityUtil.currentUserId(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(userService.approvePendingUser(id, req, approverId)));
    }

    @DeleteMapping("/pending/{id}/reject")
    public ResponseEntity<ApiResponse<String>> rejectPendingUser(
            @PathVariable Long id,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        userService.rejectPendingUser(id);
        return ResponseEntity.ok(ApiResponse.ok("User request rejected"));
    }

    // -------------------------------------------------------------------------
    // CRUD
    // -------------------------------------------------------------------------

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<UserDtos.UserResponse>>> getAllUsers(
            @RequestParam(required = false) UserRole   role,
            @RequestParam(required = false) UserStatus status,
            @RequestParam(required = false) String     search,
            @RequestParam(defaultValue = "1")  int    page,
            @RequestParam(defaultValue = "10") int    limit,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        return ResponseEntity.ok(ApiResponse.ok(
                userService.getAllUsers(role, status, search, page, limit)));
    }

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> getUserById(
            @PathVariable Long id,
            HttpServletRequest request) {
        // Managers see any user; employees can only see themselves
        Long callerId = securityUtil.currentUserId(request);
        if (!callerId.equals(id)) {
            securityUtil.requireManager(request);
        }
        return ResponseEntity.ok(ApiResponse.ok(userService.getUserById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> createUser(
            @Valid @RequestBody UserDtos.CreateUserRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long creatorId = securityUtil.currentUserId(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(userService.createUser(req, creatorId)));
    }

    @PutMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<UserDtos.UserResponse>> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserDtos.UpdateUserRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        return ResponseEntity.ok(ApiResponse.ok(userService.updateUser(id, req)));
    }

    @DeleteMapping("/{id:\\d+}")
    public ResponseEntity<ApiResponse<String>> deleteUser(
            @PathVariable Long id,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        Long callerId = securityUtil.currentUserId(request);
        userService.deleteUser(id, callerId);
        return ResponseEntity.ok(ApiResponse.ok("User deleted successfully"));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponse<String>> toggleStatus(
            @PathVariable Long id,
            @Valid @RequestBody UserDtos.ToggleStatusRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        userService.toggleUserStatus(id, req);
        String msg = Boolean.TRUE.equals(req.getIsActive()) ? "User activated" : "User deactivated";
        return ResponseEntity.ok(ApiResponse.ok(msg));
    }

    @PatchMapping("/{id}/role")
    public ResponseEntity<ApiResponse<String>> updateRole(
            @PathVariable Long id,
            @Valid @RequestBody UserDtos.UpdateRoleRequest req,
            HttpServletRequest request) {
        securityUtil.requireManager(request);
        userService.updateUserRole(id, req);
        return ResponseEntity.ok(ApiResponse.ok("Role updated successfully"));
    }
}
