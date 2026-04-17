package com.solo.utils;

import com.solo.common.BusinessException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collection;

public final class AuthUtils {
    private AuthUtils() {
    }

    public static Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BusinessException(401, "Unauthorized");
        }
        try {
            return Long.parseLong(authentication.getPrincipal().toString());
        } catch (NumberFormatException ex) {
            throw new BusinessException(401, "Invalid user context");
        }
    }

    public static String currentRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            throw new BusinessException(401, "Unauthorized");
        }
        Collection<? extends GrantedAuthority> authorities = authentication.getAuthorities();
        if (authorities == null || authorities.isEmpty()) {
            throw new BusinessException(403, "No role in current context");
        }
        String authority = authorities.iterator().next().getAuthority();
        if (authority == null || !authority.startsWith("ROLE_")) {
            throw new BusinessException(403, "Invalid role in current context");
        }
        return authority.substring(5).toLowerCase();
    }

    public static void requireRole(String role) {
        String currentRole = currentRole();
        if (!role.equalsIgnoreCase(currentRole)) {
            throw new BusinessException(403, "Forbidden");
        }
    }
}
