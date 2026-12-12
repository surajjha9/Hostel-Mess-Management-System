package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.MealOrder;
import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.OrderStatus;
import com.oned.hostelmess.model.ResponseType;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class OrderDtos {

    private OrderDtos() {
    }

    /** Student's ORDER / SKIP choice. */
    public record OrderRequest(@NotNull LocalDate date, @NotNull MealType mealType, @NotNull ResponseType response) {
    }

    public record OrderDto(Long id, LocalDate date, MealType mealType, ResponseType response, OrderStatus status,
                           Long userId, String studentName, String username, String roomNumber, Instant updatedAt) {

        public static OrderDto from(MealOrder o) {
            var u = o.getUser();
            return new OrderDto(o.getId(), o.getOrderDate(), o.getMealType(), o.getResponse(), o.getStatus(),
                    u.getId(), u.getName(), u.getUsername(), u.getRoomNumber(), o.getUpdatedAt());
        }
    }

    public record StatusUpdateRequest(@NotNull OrderStatus status) {
    }

    public record BulkStatusRequest(@NotNull LocalDate date, @NotNull MealType mealType, @NotNull OrderStatus status) {
    }

    public record BulkStatusResult(int updated) {
    }

    /** One meal card on the student dashboard: menu + my response + my feedback. */
    public record StudentMeal(MealType mealType, String items, ResponseType response, OrderStatus status,
                              boolean locked, String lockReason, Integer myRating, String myComment) {
    }

    public record StudentDay(LocalDate date, boolean editable, List<StudentMeal> meals) {
    }

    public record HistoryEntry(LocalDate date, MealType mealType, ResponseType response, OrderStatus status,
                               Integer rating) {
    }

    public record MealSummary(MealType mealType, String items, long ordered, long skipped, long noResponse,
                              long pending, long cooking, long ready, long served,
                              Double avgRating, long ratings) {
    }

    public record DaySummary(LocalDate date, long totalStudents, List<MealSummary> meals) {
    }
}
