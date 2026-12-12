package com.oned.hostelmess.model;

import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;

/** A student's 1-5 star rating (and optional comment) for a meal they ordered. */
@Entity
@Table(name = "feedback",
        uniqueConstraints = @UniqueConstraint(name = "uk_feedback_user_date_meal",
                columnNames = {"user_id", "meal_date", "meal_type"}))
public class Feedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "meal_date", nullable = false)
    private LocalDate mealDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 10)
    private MealType mealType;

    @Column(nullable = false)
    private int rating;

    @Column(length = 500)
    private String comment;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    public Feedback() {
    }

    public Feedback(User user, LocalDate mealDate, MealType mealType) {
        this.user = user;
        this.mealDate = mealDate;
        this.mealType = mealType;
    }

    @PrePersist
    @PreUpdate
    void touch() {
        createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public LocalDate getMealDate() { return mealDate; }
    public MealType getMealType() { return mealType; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public Instant getCreatedAt() { return createdAt; }
}
