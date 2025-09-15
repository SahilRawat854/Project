package com.bikerental.model.enums;

/**
 * Types of notifications in the system.
 */
public enum NotificationType {
    /**
     * Booking-related notifications
     */
    BOOKING_CONFIRMED("Booking Confirmed"),
    BOOKING_CANCELLED("Booking Cancelled"),
    BOOKING_REMINDER("Booking Reminder"),
    BOOKING_STARTED("Booking Started"),
    BOOKING_COMPLETED("Booking Completed"),
    
    /**
     * Payment-related notifications
     */
    PAYMENT_SUCCESS("Payment Successful"),
    PAYMENT_FAILED("Payment Failed"),
    PAYMENT_REFUND("Refund Processed"),
    
    /**
     * User verification notifications
     */
    VERIFICATION_APPROVED("Verification Approved"),
    VERIFICATION_REJECTED("Verification Rejected"),
    VERIFICATION_PENDING("Verification Pending"),
    
    /**
     * Bike and maintenance notifications
     */
    BIKE_NEAR_PICKUP("Bike Near Pickup Location"),
    BIKE_SERVICE_DUE("Bike Service Due"),
    BIKE_AVAILABLE("Bike Available"),
    
    /**
     * Delivery notifications
     */
    DELIVERY_ASSIGNED("Delivery Assigned"),
    DELIVERY_PICKED_UP("Package Picked Up"),
    DELIVERY_IN_TRANSIT("Package In Transit"),
    DELIVERY_DELIVERED("Package Delivered"),
    DELIVERY_FAILED("Delivery Failed"),
    
    /**
     * Speed and violation notifications
     */
    SPEED_VIOLATION("Speed Limit Exceeded"),
    PENALTY_APPLIED("Penalty Applied"),
    
    /**
     * System notifications
     */
    SYSTEM_MAINTENANCE("System Maintenance"),
    ACCOUNT_LOCKED("Account Locked"),
    PASSWORD_RESET("Password Reset"),
    
    /**
     * Promotional notifications
     */
    REWARD_EARNED("Reward Earned"),
    PROMOTION("Promotion Available"),
    
    /**
     * General notifications
     */
    GENERAL("General Notification"),
    SECURITY_ALERT("Security Alert");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this notification type is urgent
     */
    public boolean isUrgent() {
        return this == PAYMENT_FAILED || 
               this == SPEED_VIOLATION || 
               this == SECURITY_ALERT ||
               this == ACCOUNT_LOCKED ||
               this == DELIVERY_FAILED;
    }

    /**
     * Check if this notification type should be sent via email
     */
    public boolean shouldSendEmail() {
        return this == BOOKING_CONFIRMED ||
               this == VERIFICATION_APPROVED ||
               this == VERIFICATION_REJECTED ||
               this == PAYMENT_SUCCESS ||
               this == PAYMENT_REFUND ||
               this == PASSWORD_RESET ||
               this == SECURITY_ALERT;
    }

    /**
     * Check if this notification type should be sent via SMS
     */
    public boolean shouldSendSms() {
        return this == BOOKING_REMINDER ||
               this == SPEED_VIOLATION ||
               this == SECURITY_ALERT ||
               this == PASSWORD_RESET ||
               this == DELIVERY_DELIVERED;
    }

    /**
     * Check if this notification type is related to booking
     */
    public boolean isBookingRelated() {
        return name().startsWith("BOOKING_");
    }

    /**
     * Check if this notification type is related to payment
     */
    public boolean isPaymentRelated() {
        return name().startsWith("PAYMENT_");
    }

    /**
     * Check if this notification type is related to delivery
     */
    public boolean isDeliveryRelated() {
        return name().startsWith("DELIVERY_");
    }
}
