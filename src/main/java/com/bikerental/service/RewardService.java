package com.bikerental.service;

import com.bikerental.model.Booking;
import com.bikerental.model.Reward;
import com.bikerental.model.User;
import com.bikerental.model.enums.RewardStatus;
import com.bikerental.model.enums.RewardType;
import com.bikerental.repository.RewardRepository;
import com.bikerental.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Service for handling user rewards and loyalty programs.
 */
@Service
@Transactional
public class RewardService {
    private static final Logger logger = LoggerFactory.getLogger(RewardService.class);

    @Autowired
    private RewardRepository rewardRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Award points for completed booking
     */
    public void awardBookingPoints(Booking booking) {
        User user = booking.getUser();
        
        // Calculate points based on booking amount (1 point per $1)
        BigDecimal points = booking.getTotalAmount();
        
        Reward reward = new Reward();
        reward.setUser(user);
        reward.setPoints(points);
        reward.setRewardType(RewardType.POINTS);
        reward.setRewardStatus(RewardStatus.ACTIVE);
        reward.setReason("Booking completion reward");
        reward.setBookingId(booking.getId());

        rewardRepository.save(reward);
        logger.info("Awarded {} points to user {} for booking {}", points, user.getId(), booking.getId());

        // Send notification
        notificationService.sendRewardEarnedNotification(user, reward);
    }

    /**
     * Award loyalty bonus
     */
    public void awardLoyaltyBonus(Long userId, BigDecimal bonusPoints, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Reward reward = new Reward();
        reward.setUser(user);
        reward.setPoints(bonusPoints);
        reward.setRewardType(RewardType.POINTS);
        reward.setRewardStatus(RewardStatus.ACTIVE);
        reward.setReason(reason);

        rewardRepository.save(reward);
        logger.info("Awarded {} loyalty bonus points to user {}: {}", bonusPoints, userId, reason);

        notificationService.sendRewardEarnedNotification(user, reward);
    }

    /**
     * Create discount code reward
     */
    public void createDiscountReward(Long userId, String discountCode, BigDecimal discountAmount, 
                                   LocalDateTime expiryDate, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        Reward reward = new Reward();
        reward.setUser(user);
        reward.setRewardType(RewardType.DISCOUNT_CODE);
        reward.setRewardStatus(RewardStatus.ACTIVE);
        reward.setDiscountCode(discountCode);
        reward.setDiscountAmount(discountAmount);
        reward.setExpiryDate(expiryDate);
        reward.setReason(reason);

        rewardRepository.save(reward);
        logger.info("Created discount code {} for user {}: {}", discountCode, userId, reason);

        notificationService.sendRewardEarnedNotification(user, reward);
    }

    /**
     * Redeem points for credit
     */
    public void redeemPoints(Long userId, BigDecimal pointsToRedeem) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        BigDecimal availablePoints = getUserAvailablePoints(userId);
        
        if (pointsToRedeem.compareTo(availablePoints) > 0) {
            throw new RuntimeException("Insufficient points. Available: " + availablePoints + ", Requested: " + pointsToRedeem);
        }

        // Deduct points by creating a negative reward
        Reward deduction = new Reward();
        deduction.setUser(user);
        deduction.setPoints(pointsToRedeem.negate());
        deduction.setRewardType(RewardType.POINTS);
        deduction.setRewardStatus(RewardStatus.REDEEMED);
        deduction.setReason("Points redeemed for credit");

        // Create credit reward (1 point = $0.01)
        BigDecimal creditAmount = pointsToRedeem.multiply(new BigDecimal("0.01"));
        Reward credit = new Reward();
        credit.setUser(user);
        credit.setCreditAmount(creditAmount);
        credit.setRewardType(RewardType.CREDIT);
        credit.setRewardStatus(RewardStatus.ACTIVE);
        credit.setReason("Credit from points redemption");

        rewardRepository.save(deduction);
        rewardRepository.save(credit);

        logger.info("User {} redeemed {} points for ${} credit", userId, pointsToRedeem, creditAmount);

        notificationService.sendPointsRedeemedNotification(user, pointsToRedeem, creditAmount);
    }

    /**
     * Use discount code
     */
    public BigDecimal useDiscountCode(String discountCode, Long userId) {
        Reward reward = rewardRepository.findByDiscountCodeAndUserIdAndRewardStatus(
                discountCode, userId, RewardStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("Invalid or expired discount code"));

        if (reward.getExpiryDate() != null && reward.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Discount code has expired");
        }

        reward.setRewardStatus(RewardStatus.REDEEMED);
        reward.setRedeemedAt(LocalDateTime.now());
        rewardRepository.save(reward);

        logger.info("User {} used discount code {} for ${} discount", userId, discountCode, reward.getDiscountAmount());

        return reward.getDiscountAmount();
    }

    /**
     * Get user's available points
     */
    @Transactional(readOnly = true)
    public BigDecimal getUserAvailablePoints(Long userId) {
        return rewardRepository.sumPointsByUserIdAndStatus(userId, RewardStatus.ACTIVE);
    }

    /**
     * Get user's available credit
     */
    @Transactional(readOnly = true)
    public BigDecimal getUserAvailableCredit(Long userId) {
        return rewardRepository.sumCreditByUserIdAndStatus(userId, RewardStatus.ACTIVE);
    }

    /**
     * Get user's rewards
     */
    @Transactional(readOnly = true)
    public Page<Reward> getUserRewards(Long userId, Pageable pageable) {
        return rewardRepository.findByUserId(userId, pageable);
    }

    /**
     * Get user's active discount codes
     */
    @Transactional(readOnly = true)
    public List<Reward> getUserActiveDiscountCodes(Long userId) {
        return rewardRepository.findActiveDiscountCodesByUserId(userId, LocalDateTime.now());
    }

    /**
     * Expire old rewards
     */
    @Transactional
    public void expireOldRewards() {
        List<Reward> expiredRewards = rewardRepository.findExpiredRewards(LocalDateTime.now());
        
        for (Reward reward : expiredRewards) {
            reward.setRewardStatus(RewardStatus.EXPIRED);
            rewardRepository.save(reward);
        }

        logger.info("Expired {} old rewards", expiredRewards.size());
    }

    /**
     * Get reward statistics for user
     */
    @Transactional(readOnly = true)
    public RewardStatistics getUserRewardStatistics(Long userId) {
        BigDecimal totalPointsEarned = rewardRepository.sumTotalPointsEarned(userId);
        BigDecimal totalPointsRedeemed = rewardRepository.sumTotalPointsRedeemed(userId);
        BigDecimal availablePoints = getUserAvailablePoints(userId);
        BigDecimal availableCredit = getUserAvailableCredit(userId);
        long totalRewards = rewardRepository.countByUserId(userId);

        return new RewardStatistics(totalPointsEarned, totalPointsRedeemed, 
                                  availablePoints, availableCredit, totalRewards);
    }

    /**
     * Reward statistics data class
     */
    public static class RewardStatistics {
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
}
