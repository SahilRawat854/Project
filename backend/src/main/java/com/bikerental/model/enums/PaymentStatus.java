package com.bikerental.model.enums;

/**
 * Status of payments in the rental system.
 */
public enum PaymentStatus {
    /**
     * Payment not yet initiated
     */
    PENDING("Pending"),
    
    /**
     * Payment processing in progress
     */
    PROCESSING("Processing"),
    
    /**
     * Payment completed successfully
     */
    COMPLETED("Completed"),
    
    /**
     * Payment failed
     */
    FAILED("Failed"),
    
    /**
     * Payment cancelled by user
     */
    CANCELLED("Cancelled"),
    
    /**
     * Payment refunded
     */
    REFUNDED("Refunded"),
    
    /**
     * Partial refund processed
     */
    PARTIALLY_REFUNDED("Partially Refunded"),
    
    /**
     * Payment disputed
     */
    DISPUTED("Disputed");

    private final String displayName;

    PaymentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if payment is successful
     */
    public boolean isSuccessful() {
        return this == COMPLETED;
    }

    /**
     * Check if payment is in progress
     */
    public boolean isInProgress() {
        return this == PENDING || this == PROCESSING;
    }

    /**
     * Check if payment has failed
     */
    public boolean hasFailed() {
        return this == FAILED || this == CANCELLED;
    }

    /**
     * Check if payment can be refunded
     */
    public boolean canBeRefunded() {
        return this == COMPLETED;
    }

    /**
     * Check if payment is finalized (no further action possible)
     */
    public boolean isFinalized() {
        return this == COMPLETED || this == FAILED || this == CANCELLED || 
               this == REFUNDED || this == DISPUTED;
    }
}
