package com.bikerental.model;

import java.math.BigDecimal;

/**
 * Reward statistics data class
 */
public class RewardStatistics {
    private final BigDecimal totalPointsEarned;
    private final BigDecimal totalPointsRedeemed;
    private final BigDecimal availablePoints;
    private final BigDecimal availableCredit;
    private final long totalRewards;

    public RewardStatistics(BigDecimal totalPointsEarned, BigDecimal totalPointsRedeemed,
                          BigDecimal availablePoints, BigDecimal availableCredit, long totalRewards) {
        this.totalPointsEarned = totalPointsEarned;
        this.totalPointsRedeemed = totalPointsRedeemed;
        this.availablePoints = availablePoints;
        this.availableCredit = availableCredit;
        this.totalRewards = totalRewards;
    }

    // Getters
    public BigDecimal getTotalPointsEarned() { return totalPointsEarned; }
    public BigDecimal getTotalPointsRedeemed() { return totalPointsRedeemed; }
    public BigDecimal getAvailablePoints() { return availablePoints; }
    public BigDecimal getAvailableCredit() { return availableCredit; }
    public long getTotalRewards() { return totalRewards; }
}
