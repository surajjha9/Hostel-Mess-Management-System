package com.oned.hostelmess.dto;

import com.oned.hostelmess.model.MealType;

import java.time.LocalDate;
import java.util.Map;

/** Public app information used by the frontend (server date, rules). */
public record MetaDto(String name, String version, LocalDate today, String serverTime, String timezone,
                      int bookingDaysAhead, boolean cutoffEnabled, Map<MealType, String> cutoffs) {
}
