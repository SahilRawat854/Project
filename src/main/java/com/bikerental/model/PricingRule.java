package com.bikerental.model;

import com.bikerental.model.enums.PricingRuleType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Pricing rule entity for dynamic pricing and surge multipliers.
 */
@Entity
@Table(name = "pricing_rules", indexes = {
    @Index(name = "idx_name", columnList = "name"),
    @Index(name = "idx_type", columnList = "type"),
    @Index(name = "idx_active", columnList = "is_active"),
    @Index(name = "idx_priority", columnList = "priority")
})
public class PricingRule extends BaseEntity {

    @NotBlank(message = "Name is required")
    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull(message = "Pricing rule type is required")
    private PricingRuleType type;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @NotNull(message = "Priority is required")
    @Column(name = "priority", nullable = false)
    private Integer priority = 1; // Lower number = higher priority

    // Time-based conditions
    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "days_of_week")
    private String daysOfWeek; // Comma-separated: MON,TUE,WED,THU,FRI,SAT,SUN

    @Column(name = "hours_of_day")
    private String hoursOfDay; // e.g., "06:00-10:00,18:00-22:00"

    // Location-based conditions
    @Column(name = "applicable_locations")
    private String applicableLocations; // JSON array of location IDs or coordinates

    @Column(name = "location_radius", precision = 8, scale = 2)
    private BigDecimal locationRadius; // Radius in kilometers

    // Bike-based conditions
    @Column(name = "applicable_bike_types")
    private String applicableBikeTypes; // Comma-separated bike types

    @Column(name = "applicable_bike_ids")
    private String applicableBikeIds; // Comma-separated bike IDs

    // User-based conditions
    @Column(name = "applicable_user_roles")
    private String applicableUserRoles; // Comma-separated user roles

    @Column(name = "new_user_only")
    private Boolean newUserOnly = false;

    @Column(name = "minimum_bookings")
    private Integer minimumBookings; // Minimum completed bookings required

    // Booking-based conditions
    @Column(name = "minimum_duration_hours")
    private Integer minimumDurationHours;

    @Column(name = "maximum_duration_hours")
    private Integer maximumDurationHours;

    @Column(name = "minimum_amount", precision = 10, scale = 2)
    private BigDecimal minimumAmount;

    @Column(name = "booking_types")
    private String bookingTypes; // Comma-separated booking types

    // Pricing modifiers
    @Column(name = "multiplier", precision = 5, scale = 2)
    private BigDecimal multiplier; // e.g., 1.5 for 50% increase, 0.8 for 20% discount

    @Column(name = "fixed_discount", precision = 10, scale = 2)
    private BigDecimal fixedDiscount; // Fixed amount discount

    @Column(name = "percentage_discount", precision = 5, scale = 2)
    private BigDecimal percentageDiscount; // Percentage discount

    @Column(name = "maximum_discount", precision = 10, scale = 2)
    private BigDecimal maximumDiscount; // Maximum discount amount

    @Column(name = "surge_threshold")
    private Integer surgeThreshold; // Number of concurrent bookings to trigger surge

    @Column(name = "demand_multiplier", precision = 5, scale = 2)
    private BigDecimal demandMultiplier; // Additional multiplier based on demand

    // Additional parameters stored as JSON
    @Column(name = "parameters", columnDefinition = "TEXT")
    private String parameters;

    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions; // Complex conditions as JSON

    // Metadata
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "usage_count")
    private Integer usageCount = 0;

    @Column(name = "last_used_at")
    private LocalDateTime lastUsedAt;

    // Constructors
    public PricingRule() {}

    public PricingRule(String name, PricingRuleType type, Integer priority) {
        this.name = name;
        this.type = type;
        this.priority = priority;
    }

    // Helper methods
    public boolean isCurrentlyActive() {
        if (!isActive) {
            return false;
        }

        LocalDateTime now = LocalDateTime.now();
        
        if (startTime != null && now.isBefore(startTime)) {
            return false;
        }
        
        if (endTime != null && now.isAfter(endTime)) {
            return false;
        }

        return true;
    }

    public boolean appliesToTimeSlot(LocalDateTime dateTime) {
        if (!isCurrentlyActive()) {
            return false;
        }

        // Check day of week
        if (daysOfWeek != null && !daysOfWeek.isEmpty()) {
            String dayOfWeek = dateTime.getDayOfWeek().name();
            if (!daysOfWeek.contains(dayOfWeek)) {
                return false;
            }
        }

        // Check hour of day
        if (hoursOfDay != null && !hoursOfDay.isEmpty()) {
            // Implementation would check if time falls within specified hours
            // For now, simplified check
        }

        return true;
    }

    public BigDecimal calculateAdjustedPrice(BigDecimal basePrice) {
        if (!isCurrentlyActive() || basePrice == null) {
            return basePrice;
        }

        BigDecimal adjustedPrice = basePrice;

        // Apply multiplier
        if (multiplier != null) {
            adjustedPrice = adjustedPrice.multiply(multiplier);
        }

        // Apply demand multiplier
        if (demandMultiplier != null) {
            adjustedPrice = adjustedPrice.multiply(demandMultiplier);
        }

        // Apply percentage discount
        if (percentageDiscount != null) {
            BigDecimal discount = adjustedPrice.multiply(percentageDiscount).divide(new BigDecimal("100"));
            if (maximumDiscount != null && discount.compareTo(maximumDiscount) > 0) {
                discount = maximumDiscount;
            }
            adjustedPrice = adjustedPrice.subtract(discount);
        }

        // Apply fixed discount
        if (fixedDiscount != null) {
            adjustedPrice = adjustedPrice.subtract(fixedDiscount);
        }

        // Ensure price doesn't go below zero
        if (adjustedPrice.compareTo(BigDecimal.ZERO) < 0) {
            adjustedPrice = BigDecimal.ZERO;
        }

        return adjustedPrice;
    }

    public void incrementUsage() {
        this.usageCount++;
        this.lastUsedAt = LocalDateTime.now();
    }

    // Getters and Setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public PricingRuleType getType() {
        return type;
    }

    public void setType(PricingRuleType type) {
        this.type = type;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getDaysOfWeek() {
        return daysOfWeek;
    }

    public void setDaysOfWeek(String daysOfWeek) {
        this.daysOfWeek = daysOfWeek;
    }

    public String getHoursOfDay() {
        return hoursOfDay;
    }

    public void setHoursOfDay(String hoursOfDay) {
        this.hoursOfDay = hoursOfDay;
    }

    public String getApplicableLocations() {
        return applicableLocations;
    }

    public void setApplicableLocations(String applicableLocations) {
        this.applicableLocations = applicableLocations;
    }

    public BigDecimal getLocationRadius() {
        return locationRadius;
    }

    public void setLocationRadius(BigDecimal locationRadius) {
        this.locationRadius = locationRadius;
    }

    public String getApplicableBikeTypes() {
        return applicableBikeTypes;
    }

    public void setApplicableBikeTypes(String applicableBikeTypes) {
        this.applicableBikeTypes = applicableBikeTypes;
    }

    public String getApplicableBikeIds() {
        return applicableBikeIds;
    }

    public void setApplicableBikeIds(String applicableBikeIds) {
        this.applicableBikeIds = applicableBikeIds;
    }

    public String getApplicableUserRoles() {
        return applicableUserRoles;
    }

    public void setApplicableUserRoles(String applicableUserRoles) {
        this.applicableUserRoles = applicableUserRoles;
    }

    public Boolean getNewUserOnly() {
        return newUserOnly;
    }

    public void setNewUserOnly(Boolean newUserOnly) {
        this.newUserOnly = newUserOnly;
    }

    public Integer getMinimumBookings() {
        return minimumBookings;
    }

    public void setMinimumBookings(Integer minimumBookings) {
        this.minimumBookings = minimumBookings;
    }

    public Integer getMinimumDurationHours() {
        return minimumDurationHours;
    }

    public void setMinimumDurationHours(Integer minimumDurationHours) {
        this.minimumDurationHours = minimumDurationHours;
    }

    public Integer getMaximumDurationHours() {
        return maximumDurationHours;
    }

    public void setMaximumDurationHours(Integer maximumDurationHours) {
        this.maximumDurationHours = maximumDurationHours;
    }

    public BigDecimal getMinimumAmount() {
        return minimumAmount;
    }

    public void setMinimumAmount(BigDecimal minimumAmount) {
        this.minimumAmount = minimumAmount;
    }

    public String getBookingTypes() {
        return bookingTypes;
    }

    public void setBookingTypes(String bookingTypes) {
        this.bookingTypes = bookingTypes;
    }

    public BigDecimal getMultiplier() {
        return multiplier;
    }

    public void setMultiplier(BigDecimal multiplier) {
        this.multiplier = multiplier;
    }

    public BigDecimal getFixedDiscount() {
        return fixedDiscount;
    }

    public void setFixedDiscount(BigDecimal fixedDiscount) {
        this.fixedDiscount = fixedDiscount;
    }

    public BigDecimal getPercentageDiscount() {
        return percentageDiscount;
    }

    public void setPercentageDiscount(BigDecimal percentageDiscount) {
        this.percentageDiscount = percentageDiscount;
    }

    public BigDecimal getMaximumDiscount() {
        return maximumDiscount;
    }

    public void setMaximumDiscount(BigDecimal maximumDiscount) {
        this.maximumDiscount = maximumDiscount;
    }

    public Integer getSurgeThreshold() {
        return surgeThreshold;
    }

    public void setSurgeThreshold(Integer surgeThreshold) {
        this.surgeThreshold = surgeThreshold;
    }

    public BigDecimal getDemandMultiplier() {
        return demandMultiplier;
    }

    public void setDemandMultiplier(BigDecimal demandMultiplier) {
        this.demandMultiplier = demandMultiplier;
    }

    public String getParameters() {
        return parameters;
    }

    public void setParameters(String parameters) {
        this.parameters = parameters;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public LocalDateTime getLastUsedAt() {
        return lastUsedAt;
    }

    public void setLastUsedAt(LocalDateTime lastUsedAt) {
        this.lastUsedAt = lastUsedAt;
    }

    @Override
    public String toString() {
        return "PricingRule{" +
                "id=" + getId() +
                ", name='" + name + '\'' +
                ", type=" + type +
                ", isActive=" + isActive +
                ", priority=" + priority +
                '}';
    }
}
