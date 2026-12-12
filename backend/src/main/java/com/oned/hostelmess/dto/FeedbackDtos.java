package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.Feedback;
import com.oned.hostelmess.model.MealType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;

public final class FeedbackDtos {

    private FeedbackDtos() {
    }

    public record FeedbackRequest(
            @NotNull LocalDate date,
            @NotNull MealType mealType,
            @NotNull @Min(1) @Max(5) Integer rating,
            @Size(max = 500) String comment) {
    }

    public record FeedbackDto(Long id, LocalDate date, MealType mealType, int rating, String comment,
                              String studentName, String roomNumber, Instant createdAt) {

        public static FeedbackDto from(Feedback f) {
            return new FeedbackDto(f.getId(), f.getMealDate(), f.getMealType(), f.getRating(), f.getComment(),
                    f.getUser().getName(), f.getUser().getRoomNumber(), f.getCreatedAt());
        }
    }
}
