package com.oned.hostelmess.model;

/** Preparation status of a meal order. SKIPPED is used only for SKIP responses. */
public enum OrderStatus {
    PENDING,
    COOKING,
    READY,
    SERVED,
    SKIPPED;

    /** True once the kitchen has started working on the order. */
    public boolean isInKitchen() {
        return this == COOKING || this == READY || this == SERVED;
    }
}
