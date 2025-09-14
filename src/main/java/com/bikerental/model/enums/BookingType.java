package com.bikerental.model.enums;

/**
 * Types of bike rental bookings.
 */
public enum BookingType {
    /**
     * Hourly rental
     */
    HOURLY("Hourly"),
    
    /**
     * Daily rental
     */
    DAILY("Daily"),
    
    /**
     * Monthly rental
     */
    MONTHLY("Monthly"),
    
    /**
     * Subscription-based rental with auto-renewal
     */
    SUBSCRIPTION("Subscription"),
    
    /**
     * Bulk rental for delivery fleet
     */
    BULK("Bulk Delivery"),
    
    /**
     * One-time delivery booking
     */
    DELIVERY("Delivery");

    private final String displayName;

    BookingType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this booking type is for delivery
     */
    public boolean isDelivery() {
        return this == DELIVERY || this == BULK;
    }

    /**
     * Check if this booking type supports auto-renewal
     */
    public boolean supportsAutoRenewal() {
        return this == MONTHLY || this == SUBSCRIPTION;
    }

    /**
     * Check if this booking type requires subscription management
     */
    public boolean requiresSubscription() {
        return this == SUBSCRIPTION;
    }

    /**
     * Get the minimum duration for this booking type in hours
     */
    public int getMinimumDurationHours() {
        return switch (this) {
            case HOURLY -> 1;
            case DAILY -> 24;
            case MONTHLY -> 24 * 30;
            case SUBSCRIPTION -> 24 * 30;
            case BULK, DELIVERY -> 1;
        };
    }

    /**
     * Get the maximum duration for this booking type in hours
     */
    public int getMaximumDurationHours() {
        return switch (this) {
            case HOURLY -> 23;
            case DAILY -> 24 * 7; // Max 7 days
            case MONTHLY, SUBSCRIPTION -> 24 * 365; // Max 1 year
            case BULK, DELIVERY -> 24;
        };
    }
}
