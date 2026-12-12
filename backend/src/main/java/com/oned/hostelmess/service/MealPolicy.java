package com.oned.hostelmess.service;

import com.oned.hostelmess.config.AppProperties;
import com.oned.hostelmess.config.TimeProvider;
import com.oned.hostelmess.model.MealType;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.EnumMap;
import java.util.Map;

/** Business rules about when a student may still change a meal. */
@Component
public class MealPolicy {

    private final TimeProvider time;
    private final AppProperties props;
    private final Map<MealType, LocalTime> cutoffs = new EnumMap<>(MealType.class);

    public MealPolicy(TimeProvider time, AppProperties props) {
        this.time = time;
        this.props = props;
        cutoffs.put(MealType.BREAKFAST, LocalTime.parse(props.cutoff().breakfast()));
        cutoffs.put(MealType.LUNCH, LocalTime.parse(props.cutoff().lunch()));
        cutoffs.put(MealType.DINNER, LocalTime.parse(props.cutoff().dinner()));
    }

    public LocalDate today() {
        return time.today();
    }

    public int daysAhead() {
        return props.booking().daysAhead();
    }

    public boolean cutoffEnabled() {
        return props.cutoff().enabled();
    }

    public Map<MealType, LocalTime> cutoffs() {
        return cutoffs;
    }

    /** Returns null if the student may still respond, otherwise the reason why not. */
    public String lockReason(LocalDate date, MealType meal) {
        LocalDate today = time.today();
        if (date.isBefore(today)) {
            return "This date is over";
        }
        if (date.isAfter(today.plusDays(daysAhead()))) {
            return "You can plan meals only " + daysAhead() + " days ahead";
        }
        if (cutoffEnabled() && date.equals(today) && !time.nowTime().isBefore(cutoffs.get(meal))) {
            return meal.getLabel() + " booking closed at " + cutoffs.get(meal);
        }
        return null;
    }
}
