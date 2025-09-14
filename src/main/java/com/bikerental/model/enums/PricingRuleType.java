package com.bikerental.model.enums;

/**
 * Types of pricing rules in the system.
 */
public enum PricingRuleType {
    /**
     * Base pricing rule
     */
    BASE("Base Pricing"),
    
    /**
     * Time-based pricing (peak hours, weekends)
     */
    TIME_BASED("Time-based"),
    
    /**
     * Location-based pricing (different areas, airports)
     */
    LOCATION_BASED("Location-based"),
    
    /**
     * Demand-based surge pricing
     */
    SURGE("Surge Pricing"),
    
    /**
     * Seasonal pricing adjustments
     */
    SEASONAL("Seasonal"),
    
    /**
     * Promotional discount
     */
    PROMOTIONAL("Promotional"),
    
    /**
     * User-specific pricing (loyalty, new user)
     */
    USER_SPECIFIC("User-specific"),
    
    /**
     * Bike type specific pricing
     */
    BIKE_TYPE("Bike Type"),
    
    /**
     * Duration-based discounts
     */
    DURATION_BASED("Duration-based"),
    
    /**
     * Dynamic pricing based on availability
     */
    DYNAMIC("Dynamic"),
    
    /**
     * Corporate or bulk pricing
     */
    CORPORATE("Corporate"),
    
    /**
     * Early bird or advance booking discount
     */
    EARLY_BIRD("Early Bird"),
    
    /**
     * Last minute deals
     */
    LAST_MINUTE("Last Minute"),
    
    /**
     * Weather-based pricing adjustments
     */
    WEATHER_BASED("Weather-based");

    private final String displayName;

    PricingRuleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this pricing rule type increases prices
     */
    public boolean isIncreasePricing() {
        return this == SURGE || 
               this == LOCATION_BASED || 
               this == TIME_BASED;
    }

    /**
     * Check if this pricing rule type decreases prices
     */
    public boolean isDiscount() {
        return this == PROMOTIONAL || 
               this == EARLY_BIRD || 
               this == LAST_MINUTE ||
               this == DURATION_BASED;
    }

    /**
     * Check if this pricing rule type is dynamic
     */
    public boolean isDynamic() {
        return this == SURGE || 
               this == DYNAMIC || 
               this == WEATHER_BASED;
    }

    /**
     * Get default priority for this pricing rule type
     */
    public int getDefaultPriority() {
        return switch (this) {
            case BASE -> 100;
            case SURGE -> 1;
            case DYNAMIC -> 2;
            case TIME_BASED -> 10;
            case LOCATION_BASED -> 15;
            case PROMOTIONAL -> 5;
            case USER_SPECIFIC -> 20;
            case BIKE_TYPE -> 25;
            case DURATION_BASED -> 30;
            case CORPORATE -> 35;
            case EARLY_BIRD -> 40;
            case LAST_MINUTE -> 45;
            case SEASONAL -> 50;
            case WEATHER_BASED -> 55;
        };
    }
}
