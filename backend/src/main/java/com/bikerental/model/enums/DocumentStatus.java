package com.bikerental.model.enums;

/**
 * Status of document verification.
 */
public enum DocumentStatus {
    /**
     * Document uploaded, awaiting admin review
     */
    PENDING("Pending Review"),
    
    /**
     * Document approved by admin
     */
    APPROVED("Approved"),
    
    /**
     * Document rejected by admin
     */
    REJECTED("Rejected"),
    
    /**
     * Document expired and needs renewal
     */
    EXPIRED("Expired");

    private final String displayName;

    DocumentStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this status is considered valid for verification
     */
    public boolean isValid() {
        return this == APPROVED;
    }

    /**
     * Check if this status requires admin action
     */
    public boolean requiresAdminAction() {
        return this == PENDING;
    }

    /**
     * Check if this status requires user action
     */
    public boolean requiresUserAction() {
        return this == REJECTED || this == EXPIRED;
    }
}
