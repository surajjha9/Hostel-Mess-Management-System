package com.oned.hostelmess.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

/** Menu of one meal on one date. */
@Entity
@Table(name = "menus",
        uniqueConstraints = @UniqueConstraint(name = "uk_menu_date_meal", columnNames = {"menu_date", "meal_type"}))
public class Menu {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "menu_date", nullable = false)
    private LocalDate menuDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 10)
    private MealType mealType;

    @Column(nullable = false, length = 500)
    private String items;

    @Column(name = "updated_by", length = 100)
    private String updatedBy;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public Menu() {
    }

    public Menu(LocalDate menuDate, MealType mealType, String items, String updatedBy) {
        this.menuDate = menuDate;
        this.mealType = mealType;
        this.items = items;
        this.updatedBy = updatedBy;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public LocalDate getMenuDate() { return menuDate; }
    public MealType getMealType() { return mealType; }
    public String getItems() { return items; }
    public void setItems(String items) { this.items = items; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    public Instant getUpdatedAt() { return updatedAt; }
}
