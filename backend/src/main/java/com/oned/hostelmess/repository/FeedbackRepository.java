package com.oned.hostelmess.repository;

import com.oned.hostelmess.model.Feedback;
import com.oned.hostelmess.model.MealType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<Feedback, Long> {

    Optional<Feedback> findByUserIdAndMealDateAndMealType(Long userId, LocalDate date, MealType mealType);

    List<Feedback> findByUserIdAndMealDate(Long userId, LocalDate date);

    List<Feedback> findByUserIdAndMealDateBetween(Long userId, LocalDate from, LocalDate to);

    @Query("select f from Feedback f join fetch f.user where f.mealDate = :date order by f.createdAt desc")
    List<Feedback> findAllForDate(@Param("date") LocalDate date);

    List<Feedback> findByMealDateBetween(LocalDate from, LocalDate to);
}
