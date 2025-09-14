package com.bikerental.model.enums;

/**
 * User roles in the bike rental system.
 * Defines different levels of access and permissions.
 */
public enum Role {
    /**
     * Regular users who can rent bikes
     */
    ROLE_USER("User"),
    
    /**
     * Administrators with full system access
     */
    ROLE_ADMIN("Administrator"),
    
    /**
     * Fleet managers who can manage bikes and bookings
     */
    ROLE_FLEET("Fleet Manager"),
    
    /**
     * Support staff who can handle disputes and assist users
     */
    ROLE_SUPPORT("Support");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this role has admin privileges
     */
    public boolean isAdmin() {
        return this == ROLE_ADMIN;
    }

    /**
     * Check if this role can manage fleet operations
     */
    public boolean canManageFleet() {
        return this == ROLE_ADMIN || this == ROLE_FLEET;
    }

    /**
     * Check if this role can provide support
     */
    public boolean canProvideSupport() {
        return this == ROLE_ADMIN || this == ROLE_SUPPORT || this == ROLE_FLEET;
    }
}
