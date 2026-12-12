package com.oned.hostelmess.security;

import com.oned.hostelmess.model.Role;
import com.oned.hostelmess.model.User;

/** The logged-in user, available in controllers via @AuthenticationPrincipal. */
public record AuthUser(Long id, String username, String name, Role role) {

    public static AuthUser from(User user) {
        return new AuthUser(user.getId(), user.getUsername(), user.getName(), user.getRole());
    }
}
