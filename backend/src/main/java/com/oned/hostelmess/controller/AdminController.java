package com.oned.hostelmess.controller;

import com.oned.hostelmess.dto.AdminDtos.*;
import com.oned.hostelmess.dto.UserDto;
import com.oned.hostelmess.model.Role;
import com.oned.hostelmess.security.AuthUser;
import com.oned.hostelmess.service.AdminService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "6. Admin")
public class AdminController {

    private final AdminService admin;

    public AdminController(AdminService admin) {
        this.admin = admin;
    }

    @GetMapping("/users")
    @Operation(summary = "List users, optionally by role")
    public List<UserDto> users(@RequestParam(required = false) Role role) {
        return admin.listUsers(role);
    }

    @PostMapping("/users")
    @Operation(summary = "Create a student, kitchen or admin account")
    public ResponseEntity<UserDto> create(@Valid @RequestBody CreateUserRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(admin.create(req));
    }

    @PutMapping("/users/{id}")
    @Operation(summary = "Update a user's name, email and room number")
    public UserDto updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
        return admin.updateUser(id, req);
    }

    @PatchMapping("/users/{id}/active")
    @Operation(summary = "Activate or deactivate an account")
    public UserDto setActive(@PathVariable Long id, @RequestBody ActiveRequest req, @AuthenticationPrincipal AuthUser me) {
        return admin.setActive(id, req.active(), me);
    }

    @PutMapping("/users/{id}/password")
    @Operation(summary = "Reset a user's password")
    public ResponseEntity<Void> resetPassword(@PathVariable Long id, @Valid @RequestBody ResetPasswordRequest req) {
        admin.resetPassword(id, req.newPassword());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/reports")
    @Operation(summary = "Usage report for the last N days (max 90)")
    public Report report(@RequestParam(defaultValue = "7") int days) {
        return admin.report(days);
    }
}
