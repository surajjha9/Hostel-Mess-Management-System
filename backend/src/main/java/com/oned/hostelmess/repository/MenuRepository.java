package com.oned.hostelmess.repository;

import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.Menu;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Long> {

    Optional<Menu> findByMenuDateAndMealType(LocalDate menuDate, MealType mealType);

    List<Menu> findByMenuDateBetween(LocalDate from, LocalDate to);
}
