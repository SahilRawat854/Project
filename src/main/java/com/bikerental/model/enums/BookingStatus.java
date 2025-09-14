package com.bikerental.model.enums;

/**
 * Status of bookings in the rental system.
 */
public enum BookingStatus {
    /**
     * Booking created, awaiting payment
     */
    PENDING("Pending Payment"),
    
    /**
     * Payment completed, booking confirmed
     */
    CONFIRMED("Confirmed"),
    
    /**
     * Bike has been handed over, rental active
     */
    ACTIVE("Active"),
    
    /**
     * Rental completed and bike returned
     */
    COMPLETED("Completed"),
    
    /**
     * Booking cancelled by user or system
     */
    CANCELLED("Cancelled"),
    
    /**
     * User didn't show up for pickup
     */
    NO_SHOW("No Show"),
    
    /**
     * Booking expired without payment
     */
    EXPIRED("Expired");

    private final String displayName;

    BookingStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if booking is in an active state
     */
    public boolean isActive() {
        return this == ACTIVE;
    }

    /**
     * Check if booking is finalized (completed or cancelled)
     */
    public boolean isFinalized() {
        return this == COMPLETED || this == CANCELLED || this == NO_SHOW || this == EXPIRED;
    }

    /**
     * Check if booking can be cancelled
     */
    public boolean canBeCancelled() {
        return this == PENDING || this == CONFIRMED;
    }

    /**
     * Check if booking can be started
     */
    public boolean canBeStarted() {
        return this == CONFIRMED;
    }

    /**
     * Check if booking requires payment
     */
    public boolean requiresPayment() {
        return this == PENDING;
    }
}
