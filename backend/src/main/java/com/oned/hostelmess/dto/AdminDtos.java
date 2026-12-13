package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record CreateUserRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Pattern(regexp = AuthDtos.USERNAME_REGEX, message = AuthDtos.USERNAME_MESSAGE) String username,
            @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 6, max = 72, message = "must be 6-72 characters") String password,
            @NotNull Role role,
            @Size(max = 10) String roomNumber) {
    }

    public record UpdateUserRequest(
            @NotBlank @Size(max = 100) String name,
            @Email @Size(max = 120) String email,
            @Size(max = 10) String roomNumber) {
    }

    public record ActiveRequest(boolean active) {
    }

    public record ResetPasswordRequest(
            @NotBlank @Size(min = 6, max = 72, message = "must be 6-72 characters") String newPassword) {
    }

    public record DailyStat(LocalDate date, long breakfast, long lunch, long dinner, long skipped, Double avgRating) {
    }

    public record Report(int days, LocalDate from, LocalDate to, long totalStudents, long totalOrders,
                         long totalSkips, double skipRate, Double avgRating,
                         Map<MealType, Long> ordersByMeal, Map<MealType, Double> ratingByMeal,
                         List<DailyStat> daily) {
    }
}
