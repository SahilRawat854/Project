package com.bikerental.model.enums;

/**
 * Types of bikes available for rental.
 */
public enum BikeType {
    /**
     * Standard motorcycle
     */
    STANDARD("Standard"),
    
    /**
     * Sports bike
     */
    SPORTS("Sports"),
    
    /**
     * Cruiser motorcycle
     */
    CRUISER("Cruiser"),
    
    /**
     * Touring bike
     */
    TOURING("Touring"),
    
    /**
     * Scooter
     */
    SCOOTER("Scooter"),
    
    /**
     * Electric bike
     */
    ELECTRIC("Electric"),
    
    /**
     * Delivery vehicle
     */
    DELIVERY("Delivery");

    private final String displayName;

    BikeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this bike type is suitable for delivery
     */
    public boolean isDeliveryVehicle() {
        return this == DELIVERY || this == SCOOTER;
    }

    /**
     * Check if this bike type is electric
     */
    public boolean isElectric() {
        return this == ELECTRIC;
    }

    /**
     * Get the recommended service interval for this bike type (in kilometers)
     */
    public int getServiceInterval() {
        return switch (this) {
            case ELECTRIC -> 10000;
            case SCOOTER -> 3000;
            case DELIVERY -> 5000;
            default -> 8000;
        };
    }
}
