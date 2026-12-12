package com.oned.hostelmess.controller;

import com.oned.hostelmess.config.TimeProvider;
import com.oned.hostelmess.dto.FeedbackDtos.*;
import com.oned.hostelmess.dto.OrderDtos.*;
import com.oned.hostelmess.security.AuthUser;
import com.oned.hostelmess.service.FeedbackService;
import com.oned.hostelmess.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@PreAuthorize("hasRole('STUDENT')")
@Tag(name = "3. Student")
public class StudentController {

    private final StudentService students;
    private final FeedbackService feedback;
    private final TimeProvider time;

    public StudentController(StudentService students, FeedbackService feedback, TimeProvider time) {
        this.students = students;
        this.feedback = feedback;
        this.time = time;
    }

    @GetMapping("/api/student/day")
    @Operation(summary = "My meals for a day: menu, my response, status and rating")
    public StudentDay day(@AuthenticationPrincipal AuthUser me,
                          @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return students.day(me, date == null ? time.today() : date);
    }

    @PostMapping("/api/orders")
    @Operation(summary = "Order or skip a meal (one response per meal, can be changed until locked)")
    public OrderDto respond(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody OrderRequest req) {
        return students.respond(me, req);
    }

    @GetMapping("/api/student/history")
    @Operation(summary = "My meal history for the last N days (max 90)")
    public List<HistoryEntry> history(@AuthenticationPrincipal AuthUser me,
                                      @RequestParam(defaultValue = "30") int days) {
        return students.history(me, days);
    }

    @PostMapping("/api/feedback")
    @Operation(summary = "Rate a meal I ordered (1-5 stars)")
    public FeedbackDto rate(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody FeedbackRequest req) {
        return feedback.submit(me, req);
    }
}
