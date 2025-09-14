package com.bikerental.model;

import com.bikerental.model.enums.BookingStatus;
import com.bikerental.model.enums.BookingType;
import com.bikerental.model.enums.PaymentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Booking entity representing bike rentals in the system.
 * Supports hourly, daily, monthly, and subscription bookings.
 */
@Entity
@Table(name = "bookings", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_bike_id", columnList = "bike_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_start_time", columnList = "start_time"),
    @Index(name = "idx_payment_status", columnList = "payment_status")
})
public class Booking extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bike_id", nullable = false)
    @NotNull(message = "Bike is required")
    private Bike bike;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(name = "actual_start_time")
    private LocalDateTime actualStartTime;

    @Column(name = "actual_end_time")
    private LocalDateTime actualEndTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private BookingType type = BookingType.HOURLY;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status = BookingStatus.PENDING;

    @Column(name = "pickup_location")
    private String pickupLocation;

    @Column(name = "pickup_lat", precision = 10, scale = 8)
    private BigDecimal pickupLat;

    @Column(name = "pickup_lng", precision = 11, scale = 8)
    private BigDecimal pickupLng;

    @Column(name = "dropoff_location")
    private String dropoffLocation;

    @Column(name = "dropoff_lat", precision = 10, scale = 8)
    private BigDecimal dropoffLat;

    @Column(name = "dropoff_lng", precision = 11, scale = 8)
    private BigDecimal dropoffLng;

    // Pricing breakdown stored as JSON
    @Column(name = "price_breakdown", columnDefinition = "TEXT")
    private String priceBreakdown;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.0", message = "Total amount must be non-negative")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @NotNull(message = "Security deposit is required")
    @DecimalMin(value = "0.0", message = "Security deposit must be non-negative")
    @Column(name = "security_deposit", nullable = false, precision = 10, scale = 2)
    private BigDecimal securityDeposit;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.PENDING;

    // Extras and add-ons stored as JSON
    @Column(name = "extras", columnDefinition = "TEXT")
    private String extras;

    @Column(name = "helmet_included")
    private Boolean helmetIncluded = false;

    @Column(name = "navigation_device_included")
    private Boolean navigationDeviceIncluded = false;

    @Column(name = "insurance_included")
    private Boolean insuranceIncluded = false;

    @Column(name = "subscription_id")
    private String subscriptionId; // For monthly subscriptions

    @Column(name = "auto_renew")
    private Boolean autoRenew = false;

    // Handoff and return details
    @Column(name = "handoff_complete")
    private Boolean handoffComplete = false;

    @Column(name = "handoff_by")
    private String handoffBy; // Employee/admin who completed handoff

    @Column(name = "handoff_notes", columnDefinition = "TEXT")
    private String handoffNotes;

    @Column(name = "return_complete")
    private Boolean returnComplete = false;

    @Column(name = "return_by")
    private String returnBy; // Employee/admin who completed return

    @Column(name = "return_notes", columnDefinition = "TEXT")
    private String returnNotes;

    @Column(name = "return_photos")
    private String returnPhotos; // Comma-separated photo paths

    @Column(name = "damage_reported")
    private Boolean damageReported = false;

    @Column(name = "damage_cost", precision = 10, scale = 2)
    private BigDecimal damageCost = BigDecimal.ZERO;

    // Odometer readings
    @Column(name = "start_odometer")
    private Integer startOdometer;

    @Column(name = "end_odometer")
    private Integer endOdometer;

    // Speed violations and penalties
    @Column(name = "speed_violations")
    private Integer speedViolations = 0;

    @Column(name = "penalty_amount", precision = 10, scale = 2)
    private BigDecimal penaltyAmount = BigDecimal.ZERO;

    // Delivery specific fields
    @Column(name = "is_delivery")
    private Boolean isDelivery = false;

    @Column(name = "delivery_notes", columnDefinition = "TEXT")
    private String deliveryNotes;

    @Column(name = "proof_of_delivery")
    private String proofOfDelivery; // Photo path or document reference

    @Column(name = "recipient_otp")
    private String recipientOtp;

    @Column(name = "delivery_window_start")
    private LocalDateTime deliveryWindowStart;

    @Column(name = "delivery_window_end")
    private LocalDateTime deliveryWindowEnd;

    // Extension details
    @Column(name = "original_end_time")
    private LocalDateTime originalEndTime;

    @Column(name = "extension_count")
    private Integer extensionCount = 0;

    @Column(name = "extension_amount", precision = 10, scale = 2)
    private BigDecimal extensionAmount = BigDecimal.ZERO;

    // Cancellation details
    @Column(name = "cancellation_reason")
    private String cancellationReason;

    @Column(name = "cancellation_fee", precision = 10, scale = 2)
    private BigDecimal cancellationFee = BigDecimal.ZERO;

    @Column(name = "refund_amount", precision = 10, scale = 2)
    private BigDecimal refundAmount = BigDecimal.ZERO;

    // One-to-many relationships
    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Payment> payments = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TelemetryData> telemetryData = new ArrayList<>();

    @OneToMany(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Dispute> disputes = new ArrayList<>();

    // Constructors
    public Booking() {}

    public Booking(User user, Bike bike, LocalDateTime startTime, LocalDateTime endTime, BookingType type) {
        this.user = user;
        this.bike = bike;
        this.startTime = startTime;
        this.endTime = endTime;
        this.type = type;
    }

    // Helper methods
    public boolean canBeStarted() {
        return status == BookingStatus.CONFIRMED && 
               paymentStatus == PaymentStatus.COMPLETED && 
               !handoffComplete;
    }

    public boolean canBeCancelled() {
        return status == BookingStatus.PENDING || status == BookingStatus.CONFIRMED;
    }

    public boolean canBeExtended() {
        return status == BookingStatus.ACTIVE && 
               LocalDateTime.now().isBefore(endTime.minusHours(1));
    }

    public boolean isActive() {
        return status == BookingStatus.ACTIVE;
    }

    public boolean isCompleted() {
        return status == BookingStatus.COMPLETED;
    }

    public boolean requiresHandoff() {
        return status == BookingStatus.CONFIRMED && !handoffComplete;
    }

    public boolean requiresReturn() {
        return status == BookingStatus.ACTIVE && LocalDateTime.now().isAfter(endTime);
    }

    public long getDurationInHours() {
        return java.time.Duration.between(startTime, endTime).toHours();
    }

    public long getDurationInDays() {
        return java.time.Duration.between(startTime, endTime).toDays();
    }

    public List<String> getReturnPhotosList() {
        if (returnPhotos == null || returnPhotos.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(returnPhotos.split(","));
    }

    public void setReturnPhotosList(List<String> photos) {
        if (photos == null || photos.isEmpty()) {
            this.returnPhotos = null;
        } else {
            this.returnPhotos = String.join(",", photos);
        }
    }

    // Getters and Setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Bike getBike() {
        return bike;
    }

    public void setBike(Bike bike) {
        this.bike = bike;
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

    public LocalDateTime getActualStartTime() {
        return actualStartTime;
    }

    public void setActualStartTime(LocalDateTime actualStartTime) {
        this.actualStartTime = actualStartTime;
    }

    public LocalDateTime getActualEndTime() {
        return actualEndTime;
    }

    public void setActualEndTime(LocalDateTime actualEndTime) {
        this.actualEndTime = actualEndTime;
    }

    public BookingType getType() {
        return type;
    }

    public void setType(BookingType type) {
        this.type = type;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public void setPickupLocation(String pickupLocation) {
        this.pickupLocation = pickupLocation;
    }

    public BigDecimal getPickupLat() {
        return pickupLat;
    }

    public void setPickupLat(BigDecimal pickupLat) {
        this.pickupLat = pickupLat;
    }

    public BigDecimal getPickupLng() {
        return pickupLng;
    }

    public void setPickupLng(BigDecimal pickupLng) {
        this.pickupLng = pickupLng;
    }

    public String getDropoffLocation() {
        return dropoffLocation;
    }

    public void setDropoffLocation(String dropoffLocation) {
        this.dropoffLocation = dropoffLocation;
    }

    public BigDecimal getDropoffLat() {
        return dropoffLat;
    }

    public void setDropoffLat(BigDecimal dropoffLat) {
        this.dropoffLat = dropoffLat;
    }

    public BigDecimal getDropoffLng() {
        return dropoffLng;
    }

    public void setDropoffLng(BigDecimal dropoffLng) {
        this.dropoffLng = dropoffLng;
    }

    public String getPriceBreakdown() {
        return priceBreakdown;
    }

    public void setPriceBreakdown(String priceBreakdown) {
        this.priceBreakdown = priceBreakdown;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getSecurityDeposit() {
        return securityDeposit;
    }

    public void setSecurityDeposit(BigDecimal securityDeposit) {
        this.securityDeposit = securityDeposit;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getExtras() {
        return extras;
    }

    public void setExtras(String extras) {
        this.extras = extras;
    }

    public Boolean getHelmetIncluded() {
        return helmetIncluded;
    }

    public void setHelmetIncluded(Boolean helmetIncluded) {
        this.helmetIncluded = helmetIncluded;
    }

    public Boolean getNavigationDeviceIncluded() {
        return navigationDeviceIncluded;
    }

    public void setNavigationDeviceIncluded(Boolean navigationDeviceIncluded) {
        this.navigationDeviceIncluded = navigationDeviceIncluded;
    }

    public Boolean getInsuranceIncluded() {
        return insuranceIncluded;
    }

    public void setInsuranceIncluded(Boolean insuranceIncluded) {
        this.insuranceIncluded = insuranceIncluded;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public void setSubscriptionId(String subscriptionId) {
        this.subscriptionId = subscriptionId;
    }

    public Boolean getAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(Boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

    public Boolean getHandoffComplete() {
        return handoffComplete;
    }

    public void setHandoffComplete(Boolean handoffComplete) {
        this.handoffComplete = handoffComplete;
    }

    public String getHandoffBy() {
        return handoffBy;
    }

    public void setHandoffBy(String handoffBy) {
        this.handoffBy = handoffBy;
    }

    public String getHandoffNotes() {
        return handoffNotes;
    }

    public void setHandoffNotes(String handoffNotes) {
        this.handoffNotes = handoffNotes;
    }

    public Boolean getReturnComplete() {
        return returnComplete;
    }

    public void setReturnComplete(Boolean returnComplete) {
        this.returnComplete = returnComplete;
    }

    public String getReturnBy() {
        return returnBy;
    }

    public void setReturnBy(String returnBy) {
        this.returnBy = returnBy;
    }

    public String getReturnNotes() {
        return returnNotes;
    }

    public void setReturnNotes(String returnNotes) {
        this.returnNotes = returnNotes;
    }

    public String getReturnPhotos() {
        return returnPhotos;
    }

    public void setReturnPhotos(String returnPhotos) {
        this.returnPhotos = returnPhotos;
    }

    public Boolean getDamageReported() {
        return damageReported;
    }

    public void setDamageReported(Boolean damageReported) {
        this.damageReported = damageReported;
    }

    public BigDecimal getDamageCost() {
        return damageCost;
    }

    public void setDamageCost(BigDecimal damageCost) {
        this.damageCost = damageCost;
    }

    public Integer getStartOdometer() {
        return startOdometer;
    }

    public void setStartOdometer(Integer startOdometer) {
        this.startOdometer = startOdometer;
    }

    public Integer getEndOdometer() {
        return endOdometer;
    }

    public void setEndOdometer(Integer endOdometer) {
        this.endOdometer = endOdometer;
    }

    public Integer getSpeedViolations() {
        return speedViolations;
    }

    public void setSpeedViolations(Integer speedViolations) {
        this.speedViolations = speedViolations;
    }

    public BigDecimal getPenaltyAmount() {
        return penaltyAmount;
    }

    public void setPenaltyAmount(BigDecimal penaltyAmount) {
        this.penaltyAmount = penaltyAmount;
    }

    public Boolean getIsDelivery() {
        return isDelivery;
    }

    public void setIsDelivery(Boolean isDelivery) {
        this.isDelivery = isDelivery;
    }

    public String getDeliveryNotes() {
        return deliveryNotes;
    }

    public void setDeliveryNotes(String deliveryNotes) {
        this.deliveryNotes = deliveryNotes;
    }

    public String getProofOfDelivery() {
        return proofOfDelivery;
    }

    public void setProofOfDelivery(String proofOfDelivery) {
        this.proofOfDelivery = proofOfDelivery;
    }

    public String getRecipientOtp() {
        return recipientOtp;
    }

    public void setRecipientOtp(String recipientOtp) {
        this.recipientOtp = recipientOtp;
    }

    public LocalDateTime getDeliveryWindowStart() {
        return deliveryWindowStart;
    }

    public void setDeliveryWindowStart(LocalDateTime deliveryWindowStart) {
        this.deliveryWindowStart = deliveryWindowStart;
    }

    public LocalDateTime getDeliveryWindowEnd() {
        return deliveryWindowEnd;
    }

    public void setDeliveryWindowEnd(LocalDateTime deliveryWindowEnd) {
        this.deliveryWindowEnd = deliveryWindowEnd;
    }

    public LocalDateTime getOriginalEndTime() {
        return originalEndTime;
    }

    public void setOriginalEndTime(LocalDateTime originalEndTime) {
        this.originalEndTime = originalEndTime;
    }

    public Integer getExtensionCount() {
        return extensionCount;
    }

    public void setExtensionCount(Integer extensionCount) {
        this.extensionCount = extensionCount;
    }

    public BigDecimal getExtensionAmount() {
        return extensionAmount;
    }

    public void setExtensionAmount(BigDecimal extensionAmount) {
        this.extensionAmount = extensionAmount;
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
    }

    public BigDecimal getCancellationFee() {
        return cancellationFee;
    }

    public void setCancellationFee(BigDecimal cancellationFee) {
        this.cancellationFee = cancellationFee;
    }

    public BigDecimal getRefundAmount() {
        return refundAmount;
    }

    public void setRefundAmount(BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setPayments(List<Payment> payments) {
        this.payments = payments;
    }

    public List<TelemetryData> getTelemetryData() {
        return telemetryData;
    }

    public void setTelemetryData(List<TelemetryData> telemetryData) {
        this.telemetryData = telemetryData;
    }

    public List<Dispute> getDisputes() {
        return disputes;
    }

    public void setDisputes(List<Dispute> disputes) {
        this.disputes = disputes;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "id=" + getId() +
                ", user=" + (user != null ? user.getEmail() : null) +
                ", bike=" + (bike != null ? bike.getRegistrationNo() : null) +
                ", type=" + type +
                ", status=" + status +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                '}';
    }
}
