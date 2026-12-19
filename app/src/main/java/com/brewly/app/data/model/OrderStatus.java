package com.brewly.app.data.model;

import androidx.annotation.Nullable;

/** The steps of an order. The names are stored in Firestore, so they must not change. */
public enum OrderStatus {
    PENDING,
    PREPARING,
    READY,
    COMPLETED,
    CANCELLED;

    /** An unknown name counts as PENDING, so a wrong value in the database cannot crash the app. */
    public static OrderStatus fromName(String name) {
        for (OrderStatus status : values()) {
            if (status.name().equals(name)) {
                return status;
            }
        }
        return PENDING;
    }

    /** The step that staff can move this order to, or null when the order is finished. */
    @Nullable
    public OrderStatus next() {
        switch (this) {
            case PENDING:
                return PREPARING;
            case PREPARING:
                return READY;
            case READY:
                return COMPLETED;
            default:
                return null;
        }
    }

    /** The customer can cancel until the barista starts. The security rules check this too. */
    public boolean canBeCancelled() {
        return this == PENDING;
    }

    /** True while the customer still has something to collect. */
    public boolean isActive() {
        return this == PENDING || this == PREPARING || this == READY;
    }
}
