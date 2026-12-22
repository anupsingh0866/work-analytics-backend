package com.workanalytics.backend.service;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.user.UserDtos;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;

import java.util.List;

public interface UserService {

    // ── Listing ───────────────────────────────────────────────────────────────
    PageResponse<UserDtos.UserResponse>     getAllUsers(UserRole role, UserStatus status,
                                                        String search, int page, int limit);
    UserDtos.UserResponse                   getUserById(Long id);
    List<UserDtos.UserSummaryResponse>      getAllActiveManagers();
    List<UserDtos.UserSummaryResponse>      getAllActiveEmployees();

    // ── CRUD ─────────────────────────────────────────────────────────────────
    UserDtos.UserResponse   createUser(UserDtos.CreateUserRequest req, Long creatorId);
    UserDtos.UserResponse   updateUser(Long id, UserDtos.UpdateUserRequest req);
    void                    deleteUser(Long id, Long callerId);

    // ── Status / Role ─────────────────────────────────────────────────────────
    void toggleUserStatus(Long id, UserDtos.ToggleStatusRequest req);
    void updateUserRole(Long id, UserDtos.UpdateRoleRequest req);

    // ── Pending user approval ─────────────────────────────────────────────────
    List<UserDtos.PendingUserResponse>  getPendingUsers();
    UserDtos.UserResponse               approvePendingUser(Long pendingId,
                                                           UserDtos.ApprovePendingUserRequest req,
                                                           Long approverId);
    void                                rejectPendingUser(Long pendingId);
}
