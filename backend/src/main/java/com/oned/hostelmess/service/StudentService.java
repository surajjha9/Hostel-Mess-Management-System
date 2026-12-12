package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.OrderDtos.*;
import com.oned.hostelmess.exception.ApiException;
import com.oned.hostelmess.model.*;
import com.oned.hostelmess.repository.FeedbackRepository;
import com.oned.hostelmess.repository.MealOrderRepository;
import com.oned.hostelmess.repository.UserRepository;
import com.oned.hostelmess.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Everything a student does: see the day's meals, order / skip, view history. */
@Service
public class StudentService {

    private final MealOrderRepository orders;
    private final FeedbackRepository feedback;
    private final UserRepository users;
    private final MenuService menus;
    private final MealPolicy policy;

    public StudentService(MealOrderRepository orders, FeedbackRepository feedback, UserRepository users,
                          MenuService menus, MealPolicy policy) {
        this.orders = orders;
        this.feedback = feedback;
        this.users = users;
        this.menus = menus;
        this.policy = policy;
    }

    @Transactional(readOnly = true)
    public StudentDay day(AuthUser me, LocalDate date) {
        var dayMenu = menus.day(date);
        Map<MealType, MealOrder> mine = orders.findByUserIdAndOrderDate(me.id(), date).stream()
                .collect(Collectors.toMap(MealOrder::getMealType, Function.identity()));
        Map<MealType, Feedback> myFeedback = feedback.findByUserIdAndMealDate(me.id(), date).stream()
                .collect(Collectors.toMap(Feedback::getMealType, Function.identity()));

        List<StudentMeal> meals = new ArrayList<>();
        boolean anyEditable = false;
        for (var menu : dayMenu.meals()) {
            MealOrder o = mine.get(menu.mealType());
            Feedback f = myFeedback.get(menu.mealType());
            String reason = policy.lockReason(date, menu.mealType());
            if (reason == null && o != null && o.getStatus().isInKitchen()) {
                reason = "Kitchen has started preparing this meal";
            }
            anyEditable |= reason == null;
            meals.add(new StudentMeal(menu.mealType(), menu.items(),
                    o == null ? null : o.getResponse(), o == null ? null : o.getStatus(),
                    reason != null, reason,
                    f == null ? null : f.getRating(), f == null ? null : f.getComment()));
        }
        return new StudentDay(date, anyEditable, meals);
    }

    @Transactional
    public OrderDto respond(AuthUser me, OrderRequest req) {
        String reason = policy.lockReason(req.date(), req.mealType());
        if (reason != null) throw ApiException.badRequest(reason);

        MealOrder order = orders.findByUserIdAndOrderDateAndMealType(me.id(), req.date(), req.mealType())
                .orElse(null);
        if (order == null) {
            User user = users.getReferenceById(me.id());
            order = new MealOrder(user, req.date(), req.mealType(), req.response());
        } else if (order.getResponse() != req.response()) {
            if (order.getStatus().isInKitchen()) {
                throw ApiException.conflict("Kitchen has already started preparing this meal, it can no longer be changed");
            }
            order.applyResponse(req.response());
        }
        return OrderDto.from(orders.saveAndFlush(order));
    }

    @Transactional(readOnly = true)
    public List<HistoryEntry> history(AuthUser me, int days) {
        int span = Math.max(1, Math.min(days, 90));
        LocalDate to = policy.today().plusDays(policy.daysAhead());
        LocalDate from = policy.today().minusDays(span - 1L);
        Map<String, Integer> ratings = feedback.findByUserIdAndMealDateBetween(me.id(), from, to).stream()
                .collect(Collectors.toMap(f -> f.getMealDate() + "|" + f.getMealType(), Feedback::getRating));
        return orders.findByUserIdAndOrderDateBetween(me.id(), from, to).stream()
                .sorted(Comparator.comparing(MealOrder::getOrderDate).reversed()
                        .thenComparing(MealOrder::getMealType))
                .map(o -> new HistoryEntry(o.getOrderDate(), o.getMealType(), o.getResponse(), o.getStatus(),
                        ratings.get(o.getOrderDate() + "|" + o.getMealType())))
                .toList();
    }
}
