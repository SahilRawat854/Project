package com.bikerental.model.enums;

/**
 * Status of rewards in the system.
 */
public enum RewardStatus {
    /**
     * Reward is active and can be used
     */
    ACTIVE("Active"),
    
    /**
     * Reward has been used
     */
    USED("Used"),
    
    /**
     * Reward has expired
     */
    EXPIRED("Expired"),
    
    /**
     * Reward has been cancelled
     */
    CANCELLED("Cancelled"),
    
    /**
     * Reward is on hold
     */
    ON_HOLD("On Hold");

    private final String displayName;

    RewardStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if reward can be used
     */
    public boolean canBeUsed() {
        return this == ACTIVE;
    }

    /**
     * Check if reward is finalized
     */
    public boolean isFinalized() {
        return this == USED || this == EXPIRED || this == CANCELLED;
    }

    /**
     * Check if reward is available
     */
    public boolean isAvailable() {
        return this == ACTIVE;
    }
}
