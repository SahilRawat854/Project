package com.bikerental.model.enums;

/**
 * Status of bikes in the rental system.
 */
public enum BikeStatus {
    /**
     * Bike is available for rental
     */
    AVAILABLE("Available"),
    
    /**
     * Bike is currently rented
     */
    RENTED("Rented"),
    
    /**
     * Bike is under maintenance
     */
    MAINTENANCE("Under Maintenance"),
    
    /**
     * Bike is reserved for a booking
     */
    RESERVED("Reserved"),
    
    /**
     * Bike is temporarily out of service
     */
    OUT_OF_SERVICE("Out of Service");

    private final String displayName;

    BikeStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if bike can be booked with this status
     */
    public boolean canBeBooked() {
        return this == AVAILABLE;
    }

    /**
     * Check if bike is currently in use
     */
    public boolean isInUse() {
        return this == RENTED;
    }

    /**
     * Check if bike requires attention
     */
    public boolean requiresAttention() {
        return this == MAINTENANCE || this == OUT_OF_SERVICE;
    }
}
