package com.bikerental.model.enums;

/**
 * Status of disputes in the system.
 */
public enum DisputeStatus {
    /**
     * Dispute has been created and is open
     */
    OPEN("Open"),
    
    /**
     * Dispute is being actively investigated
     */
    IN_PROGRESS("In Progress"),
    
    /**
     * Dispute has been escalated to higher authority
     */
    ESCALATED("Escalated"),
    
    /**
     * Dispute has been resolved
     */
    RESOLVED("Resolved"),
    
    /**
     * Dispute has been closed without resolution
     */
    CLOSED("Closed"),
    
    /**
     * Dispute has been cancelled by user
     */
    CANCELLED("Cancelled");

    private final String displayName;

    DisputeStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if dispute is in an active state
     */
    public boolean isActive() {
        return this == OPEN || this == IN_PROGRESS || this == ESCALATED;
    }

    /**
     * Check if dispute is finalized
     */
    public boolean isFinalized() {
        return this == RESOLVED || this == CLOSED || this == CANCELLED;
    }

    /**
     * Check if dispute can be escalated
     */
    public boolean canBeEscalated() {
        return this == OPEN || this == IN_PROGRESS;
    }

    /**
     * Check if dispute can be resolved
     */
    public boolean canBeResolved() {
        return this == OPEN || this == IN_PROGRESS || this == ESCALATED;
    }

    /**
     * Check if dispute requires admin attention
     */
    public boolean requiresAttention() {
        return this == OPEN || this == ESCALATED;
    }
}
