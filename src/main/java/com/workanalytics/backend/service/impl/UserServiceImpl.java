package com.workanalytics.backend.service.impl;

import com.workanalytics.backend.dto.common.PageResponse;
import com.workanalytics.backend.dto.user.UserDtos;
import com.workanalytics.backend.entity.*;
import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.enums.UserStatus;
import com.workanalytics.backend.exception.*;
import com.workanalytics.backend.repository.*;
import com.workanalytics.backend.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository         userRepository;
    private final PendingUserRepository  pendingUserRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final PasswordEncoder        passwordEncoder;

    // ── Listing ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserDtos.UserResponse> getAllUsers(
            UserRole role, UserStatus status, String search, int page, int limit) {

        Page<User> result = userRepository.findAllFiltered(
                role, status, search, PageRequest.of(page - 1, limit));

        Page<UserDtos.UserResponse> mapped = result.map(this::toFullResponse);
        return PageResponse.of(mapped);
    }

    @Override
    @Transactional(readOnly = true)
    public UserDtos.UserResponse getUserById(Long id) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return toFullResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDtos.UserSummaryResponse> getAllActiveManagers() {
        return userRepository.findAllActiveManagers().stream()
                .map(this::toSummary).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserDtos.UserSummaryResponse> getAllActiveEmployees() {
        return userRepository.findAllActiveEmployees().stream()
                .map(this::toSummary).toList();
    }

    // ── CRUD ─────────────────────────────────────────────────────────────────

    @Override
    @Transactional
    public UserDtos.UserResponse createUser(UserDtos.CreateUserRequest req, Long creatorId) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new ConflictException("Email already in use: " + req.getEmail());
        }

        // ADMIN is never created via this endpoint — only MANAGER and EMPLOYEE
        UserRole role = req.getRole() == UserRole.ADMIN ? UserRole.EMPLOYEE : req.getRole();

        User user = User.builder()
                .name(req.getName())
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .phone(req.getPhone())
                .role(role)
                .canManageUsers(Boolean.TRUE.equals(req.getCanManageUsers())
                        && role == UserRole.MANAGER)
                .department(req.getDepartment())
                .designation(req.getDesignation())
                .location(req.getLocation())
                .status(UserStatus.ACTIVE)
                .isActive(true)
                .emailVerified(true)        // admin-created users skip verification
                .joiningDate(LocalDate.now())
                .level(1)
                .xp(0)
                .nextLevelXp(100)
                .performanceScore(BigDecimal.ZERO)
                .build();

        userRepository.save(user);
        createDefaultSettings(user);
        log.info("User created: {} by admin {}", user.getEmail(), creatorId);
        return toFullResponse(user);
    }

    @Override
    @Transactional
    public UserDtos.UserResponse updateUser(Long id, UserDtos.UpdateUserRequest req) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        if (req.getName()       != null) user.setName(req.getName());
        if (req.getPhone()      != null) user.setPhone(req.getPhone());
        if (req.getDepartment() != null) user.setDepartment(req.getDepartment());
        if (req.getDesignation()!= null) user.setDesignation(req.getDesignation());
        if (req.getLocation()   != null) user.setLocation(req.getLocation());
        if (req.getCanManageUsers() != null && user.getRole() != UserRole.EMPLOYEE) {
            user.setCanManageUsers(req.getCanManageUsers());
        }
        if (req.getIsActive() != null) {
            user.setIsActive(req.getIsActive());
            user.setStatus(Boolean.TRUE.equals(req.getIsActive())
                    ? UserStatus.ACTIVE : UserStatus.INACTIVE);
        }

        userRepository.save(user);
        return toFullResponse(user);
    }

    @Override
    @Transactional
    public void deleteUser(Long id, Long callerId) {
        if (id.equals(callerId)) {
            throw new BadRequestException("You cannot delete your own account");
        }
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        if (user.getRole() == UserRole.ADMIN) {
            throw new ForbiddenException("Admin accounts cannot be deleted via API");
        }
        userRepository.softDeleteById(id, LocalDateTime.now());
        log.info("User {} soft-deleted by {}", id, callerId);
    }

    // ── Status / Role ─────────────────────────────────────────────────────────

    @Override
    @Transactional
    public void toggleUserStatus(Long id, UserDtos.ToggleStatusRequest req) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        boolean active = Boolean.TRUE.equals(req.getIsActive());
        userRepository.updateActiveStatus(id, active,
                active ? UserStatus.ACTIVE : UserStatus.INACTIVE);
    }

    @Override
    @Transactional
    public void updateUserRole(Long id, UserDtos.UpdateRoleRequest req) {
        User user = userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        if (user.getRole() == UserRole.ADMIN) {
            throw new ForbiddenException("Cannot change role of ADMIN account");
        }
        user.setRole(req.getRole());
        // Only MANAGER can have canManageUsers=true
        user.setCanManageUsers(Boolean.TRUE.equals(req.getCanManageUsers())
                && req.getRole() == UserRole.MANAGER);
        userRepository.save(user);
    }

    // ── Pending users ─────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public List<UserDtos.PendingUserResponse> getPendingUsers() {
        return pendingUserRepository.findAllByOrderByRequestDateDesc()
                .stream()
                .map(p -> UserDtos.PendingUserResponse.builder()
                        .id(p.getId())
                        .name(p.getName())
                        .email(p.getEmail())
                        .phone(p.getPhone())
                        .requestedRole(p.getRequestedRole())
                        .department(p.getDepartment())
                        .designation(p.getDesignation())
                        .requestDate(p.getRequestDate())
                        .build())
                .toList();
    }

    @Override
    @Transactional
    public UserDtos.UserResponse approvePendingUser(Long pendingId,
                                                    UserDtos.ApprovePendingUserRequest req,
                                                    Long approverId) {
        PendingUser pending = pendingUserRepository.findById(pendingId)
                .orElseThrow(() -> new ResourceNotFoundException("Pending user", pendingId));

        if (userRepository.existsByEmail(pending.getEmail())) {
            pendingUserRepository.delete(pending);
            throw new ConflictException("Email already registered: " + pending.getEmail());
        }

        UserRole role = req.getRole() == UserRole.ADMIN ? UserRole.EMPLOYEE : req.getRole();

        User user = User.builder()
                .name(pending.getName())
                .email(pending.getEmail())
                .passwordHash(pending.getPasswordHash())
                .phone(pending.getPhone())
                .role(role)
                .canManageUsers(Boolean.TRUE.equals(req.getCanManageUsers())
                        && role == UserRole.MANAGER)
                .department(pending.getDepartment())
                .designation(pending.getDesignation())
                .status(UserStatus.ACTIVE)
                .isActive(true)
                .emailVerified(false)
                .joiningDate(LocalDate.now())
                .level(1).xp(0).nextLevelXp(100)
                .performanceScore(BigDecimal.ZERO)
                .build();

        userRepository.save(user);
        createDefaultSettings(user);
        pendingUserRepository.delete(pending);

        log.info("Pending user {} approved as {} by {}", pending.getEmail(), role, approverId);
        return toFullResponse(user);
    }

    @Override
    @Transactional
    public void rejectPendingUser(Long pendingId) {
        PendingUser pending = pendingUserRepository.findById(pendingId)
                .orElseThrow(() -> new ResourceNotFoundException("Pending user", pendingId));
        pendingUserRepository.delete(pending);
        log.info("Pending user {} rejected", pending.getEmail());
    }

    // ── Mapping helpers ───────────────────────────────────────────────────────

    private UserDtos.UserResponse toFullResponse(User user) {
        Long completed = userRepository.countCompletedTasksByUserId(user.getId());
        Long active    = userRepository.countActiveTasksByUserId(user.getId());

        return UserDtos.UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .canManageUsers(user.getCanManageUsers())
                .department(user.getDepartment())
                .designation(user.getDesignation())
                .location(user.getLocation())
                .bio(user.getBio())
                .status(user.getStatus())
                .isActive(user.getIsActive())
                .joiningDate(user.getJoiningDate())
                .lastActive(user.getLastActive())
                .level(user.getLevel())
                .xp(user.getXp())
                .nextLevelXp(user.getNextLevelXp())
                .performanceScore(user.getPerformanceScore())
                .tasksCompleted(completed)
                .activeTasks(active)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private UserDtos.UserSummaryResponse toSummary(User user) {
        return UserDtos.UserSummaryResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .avatar(user.getAvatar())
                .role(user.getRole())
                .department(user.getDepartment())
                .designation(user.getDesignation())
                .performanceScore(user.getPerformanceScore())
                .build();
    }

    private void createDefaultSettings(User user) {
        if (!userSettingsRepository.existsByUserId(user.getId())) {
            UserSettings settings = UserSettings.builder().user(user).build();
            userSettingsRepository.save(settings);
        }
    }
}
