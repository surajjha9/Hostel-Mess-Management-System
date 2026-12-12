package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.Role;
import com.oned.hostelmess.model.User;

import java.time.Instant;

/** Public view of a user (never contains the password hash). */
public record UserDto(Long id, String name, String username, String email, Role role,
                      String roomNumber, boolean active, Instant createdAt) {

    public static UserDto from(User u) {
        return new UserDto(u.getId(), u.getName(), u.getUsername(), u.getEmail(), u.getRole(),
                u.getRoomNumber(), u.isActive(), u.getCreatedAt());
    }
}
