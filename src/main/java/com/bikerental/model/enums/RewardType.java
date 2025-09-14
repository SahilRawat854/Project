package com.bikerental.model.enums;

/**
 * Types of rewards in the system.
 */
public enum RewardType {
    /**
     * Loyalty points for completed bookings
     */
    LOYALTY_POINTS("Loyalty Points"),
    
    /**
     * Referral bonus for referring new users
     */
    REFERRAL_BONUS("Referral Bonus"),
    
    /**
     * Milestone achievement reward
     */
    MILESTONE("Milestone Achievement"),
    
    /**
     * Discount coupon
     */
    DISCOUNT("Discount Coupon"),
    
    /**
     * Cashback reward
     */
    CASHBACK("Cashback"),
    
    /**
     * Promotional reward
     */
    PROMOTIONAL("Promotional Reward"),
    
    /**
     * Compensation for issues
     */
    COMPENSATION("Compensation"),
    
    /**
     * Birthday or anniversary gift
     */
    GIFT("Gift Reward"),
    
    /**
     * Seasonal or holiday bonus
     */
    SEASONAL("Seasonal Bonus"),
    
    /**
     * Customer service recovery
     */
    SERVICE_RECOVERY("Service Recovery"),
    
    /**
     * Early adopter bonus
     */
    EARLY_ADOPTER("Early Adopter"),
    
    /**
     * Contest or competition prize
     */
    CONTEST_PRIZE("Contest Prize");

    private final String displayName;

    RewardType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this reward type is automatically earned
     */
    public boolean isAutomatic() {
        return this == LOYALTY_POINTS || 
               this == MILESTONE || 
               this == REFERRAL_BONUS;
    }

    /**
     * Check if this reward type is manually issued
     */
    public boolean isManual() {
        return this == COMPENSATION || 
               this == SERVICE_RECOVERY || 
               this == GIFT ||
               this == CONTEST_PRIZE;
    }

    /**
     * Check if this reward type is promotional
     */
    public boolean isPromotional() {
        return this == PROMOTIONAL || 
               this == SEASONAL || 
               this == EARLY_ADOPTER;
    }

    /**
     * Get default points value for this reward type
     */
    public int getDefaultPoints() {
        return switch (this) {
            case LOYALTY_POINTS -> 10;
            case REFERRAL_BONUS -> 100;
            case MILESTONE -> 50;
            case DISCOUNT -> 0;
            case CASHBACK -> 0;
            case PROMOTIONAL -> 25;
            case COMPENSATION -> 50;
            case GIFT -> 20;
            case SEASONAL -> 30;
            case SERVICE_RECOVERY -> 100;
            case EARLY_ADOPTER -> 200;
            case CONTEST_PRIZE -> 500;
        };
    }

    /**
     * Get default expiry days for this reward type
     */
    public int getDefaultExpiryDays() {
        return switch (this) {
            case LOYALTY_POINTS -> 365;
            case REFERRAL_BONUS -> 180;
            case MILESTONE -> 365;
            case DISCOUNT -> 30;
            case CASHBACK -> 90;
            case PROMOTIONAL -> 60;
            case COMPENSATION -> 90;
            case GIFT -> 365;
            case SEASONAL -> 30;
            case SERVICE_RECOVERY -> 180;
            case EARLY_ADOPTER -> 365;
            case CONTEST_PRIZE -> 180;
        };
    }
}
