package com.workanalytics.backend.security;

import com.workanalytics.backend.enums.UserRole;
import com.workanalytics.backend.exception.UnauthorizedException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

/**
 * Utility for extracting the authenticated user's identity from the request.
 * Set by JwtAuthFilter as request attributes on every authenticated request.
 *
 * Usage in controllers:
 *   Long userId = securityUtil.currentUserId(request);
 *   UserRole role = securityUtil.currentUserRole(request);
 *   securityUtil.requireManager(request);
 */
@Component
public class SecurityUtil {

    // -------------------------------------------------------------------------
    // Identity extraction
    // -------------------------------------------------------------------------

    public Long currentUserId(HttpServletRequest request) {
        Object v = request.getAttribute("userId");
        if (v == null) throw new UnauthorizedException("Not authenticated");
        if (v instanceof Long   l) return l;
        if (v instanceof Integer i) return i.longValue();
        if (v instanceof String  s) return Long.parseLong(s);
        throw new UnauthorizedException("Invalid user ID in token");
    }

    public String currentUserRoleString(HttpServletRequest request) {
        Object v = request.getAttribute("userRole");
        if (v == null) throw new UnauthorizedException("Not authenticated");
        return v.toString();
    }

    public UserRole currentUserRole(HttpServletRequest request) {
        return UserRole.valueOf(currentUserRoleString(request));
    }

    // -------------------------------------------------------------------------
    // Convenience role checks — throw ForbiddenException if check fails
    // -------------------------------------------------------------------------

    public boolean isManager(HttpServletRequest request) {
        UserRole role = currentUserRole(request);
        return role == UserRole.MANAGER || role == UserRole.ADMIN;
    }

    public boolean isAdmin(HttpServletRequest request) {
        return currentUserRole(request) == UserRole.ADMIN;
    }

    public boolean isEmployee(HttpServletRequest request) {
        return currentUserRole(request) == UserRole.EMPLOYEE;
    }

    /**
     * Asserts caller is MANAGER or ADMIN — throws ForbiddenException otherwise.
     */
    public void requireManager(HttpServletRequest request) {
        if (!isManager(request)) {
            throw new com.workanalytics.backend.exception.ForbiddenException(
                    "Only managers can perform this action");
        }
    }

    /**
     * Asserts caller is ADMIN — throws ForbiddenException otherwise.
     */
    public void requireAdmin(HttpServletRequest request) {
        if (!isAdmin(request)) {
            throw new com.workanalytics.backend.exception.ForbiddenException(
                    "Only admins can perform this action");
        }
    }

    /**
     * Asserts caller owns the resource OR is a MANAGER/ADMIN.
     * Used for: "edit own task log", "view own profile" etc.
     */
    public void requireOwnerOrManager(HttpServletRequest request, Long resourceOwnerId) {
        Long callerId = currentUserId(request);
        if (!callerId.equals(resourceOwnerId) && !isManager(request)) {
            throw new com.workanalytics.backend.exception.ForbiddenException(
                    "Access denied: not the owner and not a manager");
        }
    }
}
