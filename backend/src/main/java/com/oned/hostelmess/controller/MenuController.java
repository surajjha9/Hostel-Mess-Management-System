package com.oned.hostelmess.controller;

import com.oned.hostelmess.config.TimeProvider;
import com.oned.hostelmess.dto.MenuDtos.*;
import com.oned.hostelmess.security.AuthUser;
import com.oned.hostelmess.service.MenuService;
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
@RequestMapping("/api/menus")
@Tag(name = "2. Menu")
public class MenuController {

    private final MenuService menus;
    private final TimeProvider time;

    public MenuController(MenuService menus, TimeProvider time) {
        this.menus = menus;
        this.time = time;
    }

    @GetMapping
    @Operation(summary = "Menu of one day (default: today)")
    public DayMenu day(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return menus.day(date == null ? time.today() : date);
    }

    @GetMapping("/week")
    @Operation(summary = "Menu of 7 days starting from 'start' (default: today)")
    public List<DayMenu> week(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start) {
        return menus.week(start == null ? time.today() : start, 7);
    }

    @PutMapping
    @PreAuthorize("hasAnyRole('KITCHEN','ADMIN')")
    @Operation(summary = "Create or update the menu of a meal (kitchen/admin)")
    public MenuDto upsert(@Valid @RequestBody MenuUpdateRequest req, @AuthenticationPrincipal AuthUser me) {
        return menus.upsert(req, me);
    }
}
