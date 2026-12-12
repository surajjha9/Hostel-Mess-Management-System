package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.Menu;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class MenuDtos {

    private MenuDtos() {
    }

    public record MenuDto(LocalDate date, MealType mealType, String items, String updatedBy, Instant updatedAt) {

        public static MenuDto from(Menu m) {
            return new MenuDto(m.getMenuDate(), m.getMealType(), m.getItems(), m.getUpdatedBy(), m.getUpdatedAt());
        }

        public static MenuDto empty(LocalDate date, MealType mealType) {
            return new MenuDto(date, mealType, null, null, null);
        }
    }

    public record DayMenu(LocalDate date, List<MenuDto> meals) {
    }

    public record MenuUpdateRequest(
            @NotNull LocalDate date,
            @NotNull MealType mealType,
            @NotBlank @Size(max = 500) String items) {
    }
}
