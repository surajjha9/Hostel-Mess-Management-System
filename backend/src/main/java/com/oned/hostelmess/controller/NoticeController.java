package com.oned.hostelmess.controller;

import com.oned.hostelmess.dto.NoticeDtos.*;
import com.oned.hostelmess.security.AuthUser;
import com.oned.hostelmess.service.NoticeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notices")
@Tag(name = "5. Notices")
public class NoticeController {

    private final NoticeService notices;

    public NoticeController(NoticeService notices) {
        this.notices = notices;
    }

    @GetMapping
    @Operation(summary = "Latest 20 notices")
    public List<NoticeDto> list() {
        return notices.latest();
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('KITCHEN','ADMIN')")
    @Operation(summary = "Post a notice (kitchen/admin)")
    public ResponseEntity<NoticeDto> create(@Valid @RequestBody NoticeRequest req, @AuthenticationPrincipal AuthUser me) {
        return ResponseEntity.status(HttpStatus.CREATED).body(notices.create(req, me));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('KITCHEN','ADMIN')")
    @Operation(summary = "Delete a notice (kitchen/admin)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        notices.delete(id);
        return ResponseEntity.noContent().build();
    }
}
