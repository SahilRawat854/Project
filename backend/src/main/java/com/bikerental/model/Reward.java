package com.bikerental.model;

import com.bikerental.model.enums.RewardStatus;
import com.bikerental.model.enums.RewardType;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Reward entity for tracking user rewards and loyalty points.
 */
@Entity
@Table(name = "rewards", indexes = {
    @Index(name = "idx_user_id", columnList = "user_id"),
    @Index(name = "idx_type", columnList = "type"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_expires_at", columnList = "expires_at")
})
public class Reward extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @NotNull(message = "User is required")
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    @NotNull(message = "Reward type is required")
    private RewardType type;

    @NotNull(message = "Points are required")
    @DecimalMin(value = "0", message = "Points must be non-negative")
    @Column(name = "points", nullable = false)
    private Integer points;

    @NotBlank(message = "Reason is required")
    @Column(name = "reason", nullable = false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private RewardStatus status = RewardStatus.ACTIVE;

    @Column(name = "cash_value", precision = 10, scale = 2)
    private BigDecimal cashValue;

    @Column(name = "discount_percentage", precision = 5, scale = 2)
    private BigDecimal discountPercentage;

    @Column(name = "discount_amount", precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    @Column(name = "reference_id")
    private String referenceId; // Booking ID, etc.

    @Column(name = "reference_type")
    private String referenceType; // booking, referral, milestone, etc.

    @Column(name = "coupon_code")
    private String couponCode;

    @Column(name = "minimum_order_value", precision = 10, scale = 2)
    private BigDecimal minimumOrderValue;

    @Column(name = "maximum_discount", precision = 10, scale = 2)
    private BigDecimal maximumDiscount;

    @Column(name = "usage_count")
    private Integer usageCount = 0;

    @Column(name = "max_usage_count")
    private Integer maxUsageCount = 1;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "issued_by")
    private User issuedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "used_in_booking")
    private Booking usedInBooking;

    // Constructors
    public Reward() {}

    public Reward(User user, RewardType type, Integer points, String reason) {
        this.user = user;
        this.type = type;
        this.points = points;
        this.reason = reason;
    }

    // Helper methods
    public boolean isExpired() {
        return expiresAt != null && expiresAt.isBefore(LocalDateTime.now());
    }

    public boolean isUsed() {
        return status == RewardStatus.USED;
    }

    public boolean isActive() {
        return status == RewardStatus.ACTIVE && !isExpired();
    }

    public boolean canBeUsed() {
        return isActive() && (usageCount < maxUsageCount);
    }

    public void use(Booking booking) {
        this.status = RewardStatus.USED;
        this.usedAt = LocalDateTime.now();
        this.usedInBooking = booking;
        this.usageCount++;
    }

    public void expire() {
        this.status = RewardStatus.EXPIRED;
    }

    public boolean isDiscount() {
        return type == RewardType.DISCOUNT || 
               discountPercentage != null || 
               discountAmount != null;
    }

    public BigDecimal calculateDiscount(BigDecimal orderValue) {
        if (!isActive() || orderValue == null) {
            return BigDecimal.ZERO;
        }

        if (minimumOrderValue != null && orderValue.compareTo(minimumOrderValue) < 0) {
            return BigDecimal.ZERO;
        }

        BigDecimal discount = BigDecimal.ZERO;

        if (discountAmount != null) {
            discount = discountAmount;
        } else if (discountPercentage != null) {
            discount = orderValue.multiply(discountPercentage).divide(new BigDecimal("100"));
        }

        if (maximumDiscount != null && discount.compareTo(maximumDiscount) > 0) {
            discount = maximumDiscount;
        }

        return discount;
    }

    // Getters and Setters
    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public RewardType getType() {
        return type;
    }

    public void setType(RewardType type) {
        this.type = type;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public RewardStatus getStatus() {
        return status;
    }

    public void setStatus(RewardStatus status) {
        this.status = status;
    }

    public BigDecimal getCashValue() {
        return cashValue;
    }

    public void setCashValue(BigDecimal cashValue) {
        this.cashValue = cashValue;
    }

    public BigDecimal getDiscountPercentage() {
        return discountPercentage;
    }

    public void setDiscountPercentage(BigDecimal discountPercentage) {
        this.discountPercentage = discountPercentage;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }

    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    public String getReferenceId() {
        return referenceId;
    }

    public void setReferenceId(String referenceId) {
        this.referenceId = referenceId;
    }

    public String getReferenceType() {
        return referenceType;
    }

    public void setReferenceType(String referenceType) {
        this.referenceType = referenceType;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public BigDecimal getMinimumOrderValue() {
        return minimumOrderValue;
    }

    public void setMinimumOrderValue(BigDecimal minimumOrderValue) {
        this.minimumOrderValue = minimumOrderValue;
    }

    public BigDecimal getMaximumDiscount() {
        return maximumDiscount;
    }

    public void setMaximumDiscount(BigDecimal maximumDiscount) {
        this.maximumDiscount = maximumDiscount;
    }

    public Integer getUsageCount() {
        return usageCount;
    }

    public void setUsageCount(Integer usageCount) {
        this.usageCount = usageCount;
    }

    public Integer getMaxUsageCount() {
        return maxUsageCount;
    }

    public void setMaxUsageCount(Integer maxUsageCount) {
        this.maxUsageCount = maxUsageCount;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public User getIssuedBy() {
        return issuedBy;
    }

    public void setIssuedBy(User issuedBy) {
        this.issuedBy = issuedBy;
    }

    public Booking getUsedInBooking() {
        return usedInBooking;
    }

    public void setUsedInBooking(Booking usedInBooking) {
        this.usedInBooking = usedInBooking;
    }

    @Override
    public String toString() {
        return "Reward{" +
                "id=" + getId() +
                ", user=" + (user != null ? user.getEmail() : null) +
                ", type=" + type +
                ", points=" + points +
                ", status=" + status +
                ", reason='" + reason + '\'' +
                '}';
    }
}
