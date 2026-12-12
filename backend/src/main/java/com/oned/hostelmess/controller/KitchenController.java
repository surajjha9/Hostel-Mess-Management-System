package com.oned.hostelmess.controller;

import com.oned.hostelmess.config.TimeProvider;
import com.oned.hostelmess.dto.FeedbackDtos.FeedbackDto;
import com.oned.hostelmess.dto.OrderDtos.*;
import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.OrderStatus;
import com.oned.hostelmess.service.FeedbackService;
import com.oned.hostelmess.service.KitchenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/kitchen")
@PreAuthorize("hasAnyRole('KITCHEN','ADMIN')")
@Tag(name = "4. Kitchen")
public class KitchenController {

    private final KitchenService kitchen;
    private final FeedbackService feedback;
    private final TimeProvider time;

    public KitchenController(KitchenService kitchen, FeedbackService feedback, TimeProvider time) {
        this.kitchen = kitchen;
        this.feedback = feedback;
        this.time = time;
    }

    @GetMapping("/summary")
    @Operation(summary = "Head count per meal: ordered, skipped, not responded, status, rating")
    public DaySummary summary(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return kitchen.summary(orToday(date));
    }

    @GetMapping("/orders")
    @Operation(summary = "All responses of a day, optionally filtered by meal and status")
    public List<OrderDto> orders(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                 @RequestParam(required = false) MealType mealType,
                                 @RequestParam(required = false) OrderStatus status) {
        return kitchen.list(orToday(date), mealType, status);
    }

    @PatchMapping("/orders/{id}/status")
    @Operation(summary = "Update the preparation status of one order")
    public OrderDto updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest req) {
        return kitchen.updateStatus(id, req.status());
    }

    @PatchMapping("/orders/bulk-status")
    @Operation(summary = "Update the status of every order of a meal at once")
    public BulkStatusResult bulk(@Valid @RequestBody BulkStatusRequest req) {
        return kitchen.bulkUpdate(req);
    }

    @GetMapping("/orders/export")
    @Operation(summary = "Download the day's responses as CSV (opens in Excel)")
    public ResponseEntity<byte[]> export(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate d = orToday(date);
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF}; // so Excel reads UTF-8 correctly
        byte[] body = kitchen.exportCsv(d).getBytes(StandardCharsets.UTF_8);
        byte[] out = new byte[bom.length + body.length];
        System.arraycopy(bom, 0, out, 0, bom.length);
        System.arraycopy(body, 0, out, bom.length, body.length);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"hostel-mess-orders-" + d + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(out);
    }

    @GetMapping("/feedback")
    @Operation(summary = "Student ratings and comments of a day")
    public List<FeedbackDto> feedback(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return feedback.forDate(orToday(date));
    }

    private LocalDate orToday(LocalDate date) {
        return date == null ? time.today() : date;
    }
}
