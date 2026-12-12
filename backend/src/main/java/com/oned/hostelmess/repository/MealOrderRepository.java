package com.oned.hostelmess.repository;

import com.oned.hostelmess.model.MealOrder;
import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.OrderStatus;
import com.oned.hostelmess.model.ResponseType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MealOrderRepository extends JpaRepository<MealOrder, Long> {

    Optional<MealOrder> findByUserIdAndOrderDateAndMealType(Long userId, LocalDate date, MealType mealType);

    List<MealOrder> findByUserIdAndOrderDate(Long userId, LocalDate date);

    List<MealOrder> findByUserIdAndOrderDateBetween(Long userId, LocalDate from, LocalDate to);

    @Query("select o from MealOrder o join fetch o.user u where o.orderDate = :date order by u.name")
    List<MealOrder> findAllForDate(@Param("date") LocalDate date);

    List<MealOrder> findByOrderDateBetween(LocalDate from, LocalDate to);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("update MealOrder o set o.status = :status, o.updatedAt = :now "
            + "where o.orderDate = :date and o.mealType = :meal and o.response = :response")
    int bulkUpdateStatus(@Param("date") LocalDate date,
                         @Param("meal") MealType meal,
                         @Param("response") ResponseType response,
                         @Param("status") OrderStatus status,
                         @Param("now") Instant now);
}
