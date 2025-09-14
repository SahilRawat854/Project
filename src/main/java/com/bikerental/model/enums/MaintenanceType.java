package com.bikerental.model.enums;

/**
 * Types of maintenance activities.
 */
public enum MaintenanceType {
    /**
     * Regular scheduled service
     */
    SCHEDULED_SERVICE("Scheduled Service"),
    
    /**
     * Emergency repair
     */
    EMERGENCY_REPAIR("Emergency Repair"),
    
    /**
     * Oil change
     */
    OIL_CHANGE("Oil Change"),
    
    /**
     * Tire replacement
     */
    TIRE_REPLACEMENT("Tire Replacement"),
    
    /**
     * Brake service
     */
    BRAKE_SERVICE("Brake Service"),
    
    /**
     * Engine repair
     */
    ENGINE_REPAIR("Engine Repair"),
    
    /**
     * Electrical repair
     */
    ELECTRICAL_REPAIR("Electrical Repair"),
    
    /**
     * Body work and painting
     */
    BODY_WORK("Body Work"),
    
    /**
     * Battery replacement
     */
    BATTERY_REPLACEMENT("Battery Replacement"),
    
    /**
     * Chain and sprocket replacement
     */
    CHAIN_SPROCKET("Chain & Sprocket"),
    
    /**
     * General inspection
     */
    INSPECTION("Inspection"),
    
    /**
     * Cleaning and detailing
     */
    CLEANING("Cleaning"),
    
    /**
     * Software update (for electric bikes)
     */
    SOFTWARE_UPDATE("Software Update"),
    
    /**
     * Recall service
     */
    RECALL_SERVICE("Recall Service"),
    
    /**
     * Accident damage repair
     */
    ACCIDENT_REPAIR("Accident Repair"),
    
    /**
     * Other maintenance activities
     */
    OTHER("Other");

    private final String displayName;

    MaintenanceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this maintenance type is urgent
     */
    public boolean isUrgent() {
        return this == EMERGENCY_REPAIR || 
               this == BRAKE_SERVICE || 
               this == ACCIDENT_REPAIR ||
               this == RECALL_SERVICE;
    }

    /**
     * Check if this maintenance type is scheduled/preventive
     */
    public boolean isPreventive() {
        return this == SCHEDULED_SERVICE ||
               this == OIL_CHANGE ||
               this == INSPECTION ||
               this == CLEANING;
    }

    /**
     * Get estimated duration in hours for this maintenance type
     */
    public int getEstimatedDurationHours() {
        return switch (this) {
            case OIL_CHANGE, CLEANING -> 1;
            case INSPECTION, SOFTWARE_UPDATE -> 2;
            case BATTERY_REPLACEMENT, CHAIN_SPROCKET -> 3;
            case TIRE_REPLACEMENT, BRAKE_SERVICE -> 4;
            case SCHEDULED_SERVICE -> 6;
            case ELECTRICAL_REPAIR, BODY_WORK -> 8;
            case ENGINE_REPAIR, ACCIDENT_REPAIR -> 24;
            case EMERGENCY_REPAIR, RECALL_SERVICE, OTHER -> 4;
        };
    }
}
