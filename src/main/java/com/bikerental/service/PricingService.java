package com.bikerental.service;

import com.bikerental.model.Bike;
import com.bikerental.model.Booking;
import com.bikerental.model.PricingRule;
import com.bikerental.model.enums.BookingType;
import com.bikerental.repository.PricingRuleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Service for calculating pricing and applying pricing rules.
 */
@Service
@Transactional(readOnly = true)
public class PricingService {
    private static final Logger logger = LoggerFactory.getLogger(PricingService.class);

    @Autowired
    private PricingRuleRepository pricingRuleRepository;

    @Value("${app.pricing.default-hourly-rate:15.00}")
    private BigDecimal defaultHourlyRate;

    @Value("${app.pricing.default-daily-rate:100.00}")
    private BigDecimal defaultDailyRate;

    @Value("${app.pricing.default-monthly-rate:2000.00}")
    private BigDecimal defaultMonthlyRate;

    /**
     * Calculate total booking price including add-ons
     */
    public BigDecimal calculateBookingPrice(Bike bike, BookingType type, LocalDateTime startTime, 
                                          LocalDateTime endTime, boolean helmetIncluded, 
                                          boolean navigationDeviceIncluded, boolean insuranceIncluded) {
        
        logger.debug("Calculating price for bike {} from {} to {}", bike.getId(), startTime, endTime);

        // Calculate base price
        BigDecimal basePrice = calculateBasePrice(bike, type, startTime, endTime);
        
        // Apply pricing rules
        BigDecimal adjustedPrice = applyPricingRules(basePrice, bike, type, startTime, endTime);
        
        // Add extras
        BigDecimal extrasPrice = calculateExtrasPrice(bike, type, startTime, endTime, 
                                                    helmetIncluded, navigationDeviceIncluded, insuranceIncluded);
        
        BigDecimal totalPrice = adjustedPrice.add(extrasPrice);
        
        logger.debug("Calculated total price: {} (base: {}, adjusted: {}, extras: {})", 
                    totalPrice, basePrice, adjustedPrice, extrasPrice);
        
        return totalPrice;
    }

    /**
     * Calculate extension price
     */
    public BigDecimal calculateExtensionPrice(Booking booking, LocalDateTime newEndTime) {
        long extensionHours = ChronoUnit.HOURS.between(booking.getEndTime(), newEndTime);
        BigDecimal hourlyRate = booking.getBike().getBasePriceHourly();
        
        // Apply a small premium for extensions
        BigDecimal extensionRate = hourlyRate.multiply(new BigDecimal("1.2"));
        
        return extensionRate.multiply(new BigDecimal(extensionHours));
    }

    /**
     * Calculate base price without rules or extras
     */
    private BigDecimal calculateBasePrice(Bike bike, BookingType type, LocalDateTime startTime, LocalDateTime endTime) {
        BigDecimal basePrice;
        
        switch (type) {
            case HOURLY:
                long hours = ChronoUnit.HOURS.between(startTime, endTime);
                if (hours == 0) hours = 1; // Minimum 1 hour
                basePrice = bike.getBasePriceHourly().multiply(new BigDecimal(hours));
                break;
                
            case DAILY:
                long days = ChronoUnit.DAYS.between(startTime, endTime);
                if (days == 0) days = 1; // Minimum 1 day
                basePrice = bike.getBasePriceDaily().multiply(new BigDecimal(days));
                break;
                
            case MONTHLY:
            case SUBSCRIPTION:
                long months = ChronoUnit.DAYS.between(startTime, endTime) / 30;
                if (months == 0) months = 1; // Minimum 1 month
                basePrice = bike.getBasePriceMonthly().multiply(new BigDecimal(months));
                break;
                
            case DELIVERY:
            case BULK:
                // For delivery, use hourly rate with minimum charge
                long deliveryHours = ChronoUnit.HOURS.between(startTime, endTime);
                if (deliveryHours == 0) deliveryHours = 1;
                basePrice = bike.getBasePriceHourly().multiply(new BigDecimal(deliveryHours));
                break;
                
            default:
                basePrice = bike.getBasePriceHourly();
        }
        
        return basePrice;
    }

    /**
     * Apply pricing rules to adjust the base price
     */
    private BigDecimal applyPricingRules(BigDecimal basePrice, Bike bike, BookingType type, 
                                       LocalDateTime startTime, LocalDateTime endTime) {
        
        // Get active pricing rules sorted by priority
        List<PricingRule> rules = pricingRuleRepository.findActiveRulesOrderedByPriority();
        
        BigDecimal adjustedPrice = basePrice;
        
        for (PricingRule rule : rules) {
            if (ruleApplies(rule, bike, type, startTime, endTime)) {
                adjustedPrice = rule.calculateAdjustedPrice(adjustedPrice);
                rule.incrementUsage();
                logger.debug("Applied pricing rule '{}': {} -> {}", rule.getName(), basePrice, adjustedPrice);
            }
        }
        
        return adjustedPrice;
    }

    /**
     * Calculate price for extras (helmet, navigation, insurance)
     */
    private BigDecimal calculateExtrasPrice(Bike bike, BookingType type, LocalDateTime startTime, 
                                          LocalDateTime endTime, boolean helmetIncluded, 
                                          boolean navigationDeviceIncluded, boolean insuranceIncluded) {
        
        BigDecimal extrasPrice = BigDecimal.ZERO;
        
        // Calculate duration for extras pricing
        long hours = ChronoUnit.HOURS.between(startTime, endTime);
        if (hours == 0) hours = 1;
        
        if (helmetIncluded && bike.getHelmetAvailable()) {
            extrasPrice = extrasPrice.add(bike.getHelmetPrice().multiply(new BigDecimal(hours)));
        }
        
        if (navigationDeviceIncluded && bike.getNavigationDeviceAvailable()) {
            extrasPrice = extrasPrice.add(bike.getNavigationDevicePrice().multiply(new BigDecimal(hours)));
        }
        
        if (insuranceIncluded && bike.getInsuranceAvailable()) {
            extrasPrice = extrasPrice.add(bike.getInsurancePrice().multiply(new BigDecimal(hours)));
        }
        
        return extrasPrice;
    }

    /**
     * Check if a pricing rule applies to the current booking
     */
    private boolean ruleApplies(PricingRule rule, Bike bike, BookingType type, 
                              LocalDateTime startTime, LocalDateTime endTime) {
        
        // Check if rule is currently active
        if (!rule.isCurrentlyActive()) {
            return false;
        }
        
        // Check time-based conditions
        if (!rule.appliesToTimeSlot(startTime)) {
            return false;
        }
        
        // Check bike type conditions
        if (rule.getApplicableBikeTypes() != null && !rule.getApplicableBikeTypes().isEmpty()) {
            if (!rule.getApplicableBikeTypes().contains(bike.getType().name())) {
                return false;
            }
        }
        
        // Check specific bike IDs
        if (rule.getApplicableBikeIds() != null && !rule.getApplicableBikeIds().isEmpty()) {
            if (!rule.getApplicableBikeIds().contains(bike.getId().toString())) {
                return false;
            }
        }
        
        // Check booking type conditions
        if (rule.getBookingTypes() != null && !rule.getBookingTypes().isEmpty()) {
            if (!rule.getBookingTypes().contains(type.name())) {
                return false;
            }
        }
        
        // Check duration conditions
        long durationHours = ChronoUnit.HOURS.between(startTime, endTime);
        
        if (rule.getMinimumDurationHours() != null && durationHours < rule.getMinimumDurationHours()) {
            return false;
        }
        
        if (rule.getMaximumDurationHours() != null && durationHours > rule.getMaximumDurationHours()) {
            return false;
        }
        
        return true;
    }

    /**
     * Get pricing estimate without creating a booking
     */
    public PricingEstimate getPricingEstimate(Long bikeId, BookingType type, LocalDateTime startTime, 
                                            LocalDateTime endTime, boolean helmetIncluded, 
                                            boolean navigationDeviceIncluded, boolean insuranceIncluded) {
        
        // This would require bike repository access
        // For now, return a basic estimate
        
        long hours = ChronoUnit.HOURS.between(startTime, endTime);
        if (hours == 0) hours = 1;
        
        BigDecimal basePrice;
        switch (type) {
            case HOURLY:
                basePrice = defaultHourlyRate.multiply(new BigDecimal(hours));
                break;
            case DAILY:
                long days = ChronoUnit.DAYS.between(startTime, endTime);
                if (days == 0) days = 1;
                basePrice = defaultDailyRate.multiply(new BigDecimal(days));
                break;
            case MONTHLY:
                long months = ChronoUnit.DAYS.between(startTime, endTime) / 30;
                if (months == 0) months = 1;
                basePrice = defaultMonthlyRate.multiply(new BigDecimal(months));
                break;
            default:
                basePrice = defaultHourlyRate.multiply(new BigDecimal(hours));
        }
        
        BigDecimal extrasPrice = BigDecimal.ZERO;
        if (helmetIncluded) {
            extrasPrice = extrasPrice.add(new BigDecimal("5.00").multiply(new BigDecimal(hours)));
        }
        if (navigationDeviceIncluded) {
            extrasPrice = extrasPrice.add(new BigDecimal("10.00").multiply(new BigDecimal(hours)));
        }
        if (insuranceIncluded) {
            extrasPrice = extrasPrice.add(new BigDecimal("15.00").multiply(new BigDecimal(hours)));
        }
        
        BigDecimal totalPrice = basePrice.add(extrasPrice);
        
        return new PricingEstimate(basePrice, extrasPrice, totalPrice, BigDecimal.ZERO);
    }

    /**
     * Pricing estimate data class
     */
    public static class PricingEstimate {
        private final BigDecimal basePrice;
        private final BigDecimal extrasPrice;
        private final BigDecimal totalPrice;
        private final BigDecimal discount;

        public PricingEstimate(BigDecimal basePrice, BigDecimal extrasPrice, BigDecimal totalPrice, BigDecimal discount) {
            this.basePrice = basePrice;
            this.extrasPrice = extrasPrice;
            this.totalPrice = totalPrice;
            this.discount = discount;
        }

        // Getters
        public BigDecimal getBasePrice() { return basePrice; }
        public BigDecimal getExtrasPrice() { return extrasPrice; }
        public BigDecimal getTotalPrice() { return totalPrice; }
        public BigDecimal getDiscount() { return discount; }
    }
}
