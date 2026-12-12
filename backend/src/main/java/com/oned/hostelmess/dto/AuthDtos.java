package com.oned.hostelmess.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public static final String USERNAME_REGEX = "^[a-zA-Z0-9._]{3,30}$";
    public static final String USERNAME_MESSAGE = "3-30 characters: letters, numbers, dot or underscore";

    public record LoginRequest(
            @NotBlank String username,
            @NotBlank String password) {
    }

    public record RegisterRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Pattern(regexp = USERNAME_REGEX, message = USERNAME_MESSAGE) String username,
            @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 72, message = "must be 6-72 characters") String password,
            @NotBlank @Size(max = 10) String roomNumber) {
    }

    public record AuthResponse(String token, long expiresIn, UserDto user) {
    }

    public record UpdateProfileRequest(
            @NotBlank @Size(max = 100) String name,
            @Email @Size(max = 120) String email,
            @Size(max = 10) String roomNumber) {
    }

    public record ChangePasswordRequest(
            @NotBlank String currentPassword,
            @NotBlank @Size(min = 6, max = 72, message = "must be 6-72 characters") String newPassword) {
    }
}
