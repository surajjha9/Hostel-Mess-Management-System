package com.oned.hostelmess.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

/**
 * A student's response (ORDER or SKIP) for one meal on one date.
 * The unique constraint guarantees one response per student per meal per day.
 */
@Entity
@Table(name = "meal_orders",
        uniqueConstraints = @UniqueConstraint(name = "uk_order_user_date_meal",
                columnNames = {"user_id", "order_date", "meal_type"}),
        indexes = @Index(name = "idx_order_date", columnList = "order_date"))
public class MealOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 10)
    private MealType mealType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private ResponseType response;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private OrderStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at")
    private Instant updatedAt;

    public MealOrder() {
    }

    public MealOrder(User user, LocalDate orderDate, MealType mealType, ResponseType response) {
        this.user = user;
        this.orderDate = orderDate;
        this.mealType = mealType;
        applyResponse(response);
    }

    /** Sets the response and the matching starting status. */
    public void applyResponse(ResponseType response) {
        this.response = response;
        this.status = response == ResponseType.ORDER ? OrderStatus.PENDING : OrderStatus.SKIPPED;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getOrderDate() { return orderDate; }
    public MealType getMealType() { return mealType; }
    public ResponseType getResponse() { return response; }
    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
