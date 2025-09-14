package com.bikerental.model.enums;

/**
 * User verification status based on document verification.
 * Users must be VERIFIED to create bookings.
 */
public enum VerificationStatus {
    /**
     * User has not uploaded required documents
     */
    UNVERIFIED("Unverified"),
    
    /**
     * Documents uploaded, pending admin review
     */
    PENDING("Pending Review"),
    
    /**
     * Documents verified, user can book bikes
     */
    VERIFIED("Verified"),
    
    /**
     * Documents rejected, user needs to re-upload
     */
    REJECTED("Rejected"),
    
    /**
     * User account suspended due to violations
     */
    SUSPENDED("Suspended");

    private final String displayName;

    VerificationStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if user can create bookings with this status
     */
    public boolean canBook() {
        return this == VERIFIED;
    }

    /**
     * Check if this status requires action from user
     */
    public boolean requiresUserAction() {
        return this == UNVERIFIED || this == REJECTED;
    }

    /**
     * Check if this status requires admin action
     */
    public boolean requiresAdminAction() {
        return this == PENDING;
    }
}
