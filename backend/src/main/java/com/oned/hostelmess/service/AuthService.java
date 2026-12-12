package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.AuthDtos.*;
import com.oned.hostelmess.dto.UserDto;
import com.oned.hostelmess.exception.ApiException;
import com.oned.hostelmess.model.Role;
import com.oned.hostelmess.model.User;
import com.oned.hostelmess.repository.UserRepository;
import com.oned.hostelmess.security.AuthUser;
import com.oned.hostelmess.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByUsernameIgnoreCase(req.username().trim())
                .filter(u -> encoder.matches(req.password(), u.getPasswordHash()))
                .orElseThrow(() -> ApiException.unauthorized("Invalid username or password"));
        if (!user.isActive()) {
            throw ApiException.forbidden("Your account is deactivated. Please contact the hostel admin.");
        }
        return new AuthResponse(jwt.generate(user), jwt.ttlSeconds(), UserDto.from(user));
    }

    /** Self-registration is only for students. Kitchen/admin accounts are created by the admin. */
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String username = req.username().trim().toLowerCase();
        if (users.existsByUsernameIgnoreCase(username)) {
            throw ApiException.conflict("Username '" + username + "' is already taken");
        }
        User user = new User(req.name().trim(), username, encoder.encode(req.password()), Role.STUDENT,
                req.roomNumber().trim());
        user.setEmail(blankToNull(req.email()));
        users.save(user);
        return new AuthResponse(jwt.generate(user), jwt.ttlSeconds(), UserDto.from(user));
    }

    @Transactional(readOnly = true)
    public UserDto me(AuthUser me) {
        return UserDto.from(load(me.id()));
    }

    @Transactional
    public UserDto updateProfile(AuthUser me, UpdateProfileRequest req) {
        User user = load(me.id());
        user.setName(req.name().trim());
        user.setEmail(blankToNull(req.email()));
        if (user.getRole() == Role.STUDENT) {
            String room = blankToNull(req.roomNumber());
            if (room == null) throw ApiException.badRequest("Room number is required for students");
            user.setRoomNumber(room);
        }
        return UserDto.from(user);
    }

    @Transactional
    public void changePassword(AuthUser me, ChangePasswordRequest req) {
        User user = load(me.id());
        if (!encoder.matches(req.currentPassword(), user.getPasswordHash())) {
            throw ApiException.badRequest("Current password is incorrect");
        }
        user.setPasswordHash(encoder.encode(req.newPassword()));
    }

    private User load(Long id) {
        return users.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
    }

    static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }
}
