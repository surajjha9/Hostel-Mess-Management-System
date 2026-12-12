package com.oned.hostelmess.controller;

import com.oned.hostelmess.dto.AuthDtos.*;
import com.oned.hostelmess.dto.UserDto;
import com.oned.hostelmess.security.AuthUser;
import com.oned.hostelmess.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "1. Authentication & Profile")
public class AuthController {

    private final AuthService auth;

    public AuthController(AuthService auth) {
        this.auth = auth;
    }

    @PostMapping("/api/auth/login")
    @Operation(summary = "Log in and receive a JWT token")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return auth.login(req);
    }

    @PostMapping("/api/auth/register")
    @Operation(summary = "Register a new student account")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auth.register(req));
    }

    @GetMapping("/api/auth/me")
    @Operation(summary = "Current logged-in user")
    public UserDto me(@AuthenticationPrincipal AuthUser me) {
        return auth.me(me);
    }

    @PutMapping("/api/profile")
    @Operation(summary = "Update my name, email and room number")
    public UserDto updateProfile(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody UpdateProfileRequest req) {
        return auth.updateProfile(me, req);
    }

    @PutMapping("/api/profile/password")
    @Operation(summary = "Change my password")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal AuthUser me,
                                               @Valid @RequestBody ChangePasswordRequest req) {
        auth.changePassword(me, req);
        return ResponseEntity.noContent().build();
    }
}
