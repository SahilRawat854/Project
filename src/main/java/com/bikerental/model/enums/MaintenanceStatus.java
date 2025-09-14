package com.bikerental.model.enums;

/**
 * Status of maintenance activities.
 */
public enum MaintenanceStatus {
    /**
     * Maintenance has been scheduled
     */
    SCHEDULED("Scheduled"),
    
    /**
     * Maintenance is currently in progress
     */
    IN_PROGRESS("In Progress"),
    
    /**
     * Maintenance has been completed
     */
    COMPLETED("Completed"),
    
    /**
     * Maintenance has been cancelled
     */
    CANCELLED("Cancelled"),
    
    /**
     * Maintenance is on hold
     */
    ON_HOLD("On Hold"),
    
    /**
     * Maintenance is overdue
     */
    OVERDUE("Overdue");

    private final String displayName;

    MaintenanceStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if maintenance is active
     */
    public boolean isActive() {
        return this == IN_PROGRESS;
    }

    /**
     * Check if maintenance is finalized
     */
    public boolean isFinalized() {
        return this == COMPLETED || this == CANCELLED;
    }

    /**
     * Check if maintenance can be started
     */
    public boolean canBeStarted() {
        return this == SCHEDULED || this == ON_HOLD;
    }

    /**
     * Check if maintenance requires attention
     */
    public boolean requiresAttention() {
        return this == OVERDUE || this == ON_HOLD;
    }
}
