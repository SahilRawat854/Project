package com.bikerental.model.enums;

/**
 * Types of payments in the rental system.
 */
public enum PaymentType {
    /**
     * Rental fee payment
     */
    RENTAL("Rental Fee"),
    
    /**
     * Security deposit
     */
    DEPOSIT("Security Deposit"),
    
    /**
     * Extension fee
     */
    EXTENSION("Extension Fee"),
    
    /**
     * Penalty payment
     */
    PENALTY("Penalty"),
    
    /**
     * Damage cost
     */
    DAMAGE("Damage Cost"),
    
    /**
     * Cancellation fee
     */
    CANCELLATION("Cancellation Fee"),
    
    /**
     * Add-on charges (helmet, navigation, insurance)
     */
    ADDON("Add-on Charges"),
    
    /**
     * Refund payment
     */
    REFUND("Refund"),
    
    /**
     * Subscription payment
     */
    SUBSCRIPTION("Subscription"),
    
    /**
     * Fleet rental payment
     */
    FLEET("Fleet Rental");

    private final String displayName;

    PaymentType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Check if this payment type is a charge (debit)
     */
    public boolean isCharge() {
        return this != REFUND;
    }

    /**
     * Check if this payment type is a refund (credit)
     */
    public boolean isRefund() {
        return this == REFUND;
    }

    /**
     * Check if this payment type is for security deposit
     */
    public boolean isDeposit() {
        return this == DEPOSIT;
    }

    /**
     * Check if this payment type is recurring
     */
    public boolean isRecurring() {
        return this == SUBSCRIPTION;
    }
}
