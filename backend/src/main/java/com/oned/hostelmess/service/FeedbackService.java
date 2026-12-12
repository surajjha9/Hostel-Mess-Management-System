package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.FeedbackDtos.*;
import com.oned.hostelmess.exception.ApiException;
import com.oned.hostelmess.model.Feedback;
import com.oned.hostelmess.model.ResponseType;
import com.oned.hostelmess.repository.FeedbackRepository;
import com.oned.hostelmess.repository.MealOrderRepository;
import com.oned.hostelmess.repository.UserRepository;
import com.oned.hostelmess.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedback;
    private final MealOrderRepository orders;
    private final UserRepository users;
    private final MealPolicy policy;

    public FeedbackService(FeedbackRepository feedback, MealOrderRepository orders, UserRepository users,
                           MealPolicy policy) {
        this.feedback = feedback;
        this.orders = orders;
        this.users = users;
        this.policy = policy;
    }

    /** A student can rate a meal only if they ordered it and the day has come (not for future dates). */
    @Transactional
    public FeedbackDto submit(AuthUser me, FeedbackRequest req) {
        if (req.date().isAfter(policy.today())) {
            throw ApiException.badRequest("You can rate a meal only after it is served");
        }
        boolean ordered = orders.findByUserIdAndOrderDateAndMealType(me.id(), req.date(), req.mealType())
                .map(o -> o.getResponse() == ResponseType.ORDER)
                .orElse(false);
        if (!ordered) {
            throw ApiException.badRequest("You can rate only the meals you ordered");
        }
        Feedback f = feedback.findByUserIdAndMealDateAndMealType(me.id(), req.date(), req.mealType())
                .orElseGet(() -> new Feedback(users.getReferenceById(me.id()), req.date(), req.mealType()));
        f.setRating(req.rating());
        f.setComment(AuthService.blankToNull(req.comment()));
        return FeedbackDto.from(feedback.saveAndFlush(f));
    }

    @Transactional(readOnly = true)
    public List<FeedbackDto> forDate(LocalDate date) {
        return feedback.findAllForDate(date).stream().map(FeedbackDto::from).toList();
    }
}
