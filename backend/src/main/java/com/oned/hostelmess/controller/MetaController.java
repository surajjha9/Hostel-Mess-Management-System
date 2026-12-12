package com.oned.hostelmess.controller;

import com.oned.hostelmess.config.TimeProvider;
import com.oned.hostelmess.dto.MetaDto;
import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.service.MealPolicy;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;

@RestController
@Tag(name = "0. System")
public class MetaController {

    private final TimeProvider time;
    private final MealPolicy policy;

    public MetaController(TimeProvider time, MealPolicy policy) {
        this.time = time;
        this.policy = policy;
    }

    @GetMapping("/api/health")
    @Operation(summary = "Health check (used by hosting platforms)")
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }

    @GetMapping("/api/meta")
    @Operation(summary = "Server date, time zone and booking rules")
    public MetaDto meta() {
        Map<MealType, String> cutoffs = new EnumMap<>(MealType.class);
        policy.cutoffs().forEach((k, v) -> cutoffs.put(k, v.toString()));
        return new MetaDto("Hostel-Mess", "1.0.0", time.today(),
                time.nowTime().format(DateTimeFormatter.ofPattern("HH:mm")), time.zone().getId(),
                policy.daysAhead(), policy.cutoffEnabled(), cutoffs);
    }
}
