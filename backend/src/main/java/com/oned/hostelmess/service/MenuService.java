package com.oned.hostelmess.service;

import com.oned.hostelmess.dto.MenuDtos.*;
import com.oned.hostelmess.model.MealType;
import com.oned.hostelmess.model.Menu;
import com.oned.hostelmess.repository.MenuRepository;
import com.oned.hostelmess.security.AuthUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MenuService {

    private final MenuRepository menus;

    public MenuService(MenuRepository menus) {
        this.menus = menus;
    }

    @Transactional(readOnly = true)
    public DayMenu day(LocalDate date) {
        return week(date, 1).get(0);
    }

    /** Menus for {@code days} consecutive days; meals without a menu have items = null. */
    @Transactional(readOnly = true)
    public List<DayMenu> week(LocalDate start, int days) {
        Map<String, Menu> byKey = menus.findByMenuDateBetween(start, start.plusDays(days - 1L)).stream()
                .collect(Collectors.toMap(m -> key(m.getMenuDate(), m.getMealType()), Function.identity()));
        List<DayMenu> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate d = start.plusDays(i);
            List<MenuDto> meals = new ArrayList<>();
            for (MealType meal : MealType.values()) {
                Menu m = byKey.get(key(d, meal));
                meals.add(m == null ? MenuDto.empty(d, meal) : MenuDto.from(m));
            }
            result.add(new DayMenu(d, meals));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public String itemsFor(LocalDate date, MealType meal) {
        return menus.findByMenuDateAndMealType(date, meal).map(Menu::getItems).orElse(null);
    }

    @Transactional
    public MenuDto upsert(MenuUpdateRequest req, AuthUser by) {
        String items = req.items().trim().replaceAll("\\s+", " ");
        Menu menu = menus.findByMenuDateAndMealType(req.date(), req.mealType())
                .orElseGet(() -> new Menu(req.date(), req.mealType(), items, by.name()));
        menu.setItems(items);
        menu.setUpdatedBy(by.name());
        return MenuDto.from(menus.saveAndFlush(menu));
    }

    private static String key(LocalDate d, MealType m) {
        return d + "|" + m;
    }
}
