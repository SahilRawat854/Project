package com.bikerental.repository;

import com.bikerental.model.Reward;
import com.bikerental.model.enums.RewardStatus;
import com.bikerental.model.enums.RewardType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Reward entity operations.
 */
@Repository
public interface RewardRepository extends JpaRepository<Reward, Long> {

    /**
     * Find rewards by user
     */
    Page<Reward> findByUserId(Long userId, Pageable pageable);

    /**
     * Find rewards by user and status
     */
    Page<Reward> findByUserIdAndStatus(Long userId, RewardStatus status, Pageable pageable);

    /**
     * Find rewards by type
     */
    Page<Reward> findByType(RewardType type, Pageable pageable);

    /**
     * Find rewards by status
     */
    Page<Reward> findByStatus(RewardStatus status, Pageable pageable);

    /**
     * Find discount code by code and user
     */
    Optional<Reward> findByDiscountCodeAndUserIdAndStatus(String discountCode, Long userId, RewardStatus status);

    /**
     * Find active discount codes for user
     */
    @Query("SELECT r FROM Reward r WHERE r.user.id = :userId AND r.type = 'DISCOUNT_CODE' " +
           "AND r.status = 'ACTIVE' AND (r.expiresAt IS NULL OR r.expiresAt > :now)")
    List<Reward> findActiveDiscountCodesByUserId(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /**
     * Sum points by user and status
     */
    @Query("SELECT COALESCE(SUM(r.points), 0) FROM Reward r WHERE r.user.id = :userId AND r.status = :status")
    BigDecimal sumPointsByUserIdAndStatus(@Param("userId") Long userId, @Param("status") RewardStatus status);

    /**
     * Sum credit by user and status
     */
    @Query("SELECT COALESCE(SUM(r.cashValue), 0) FROM Reward r WHERE r.user.id = :userId AND r.status = :status")
    BigDecimal sumCreditByUserIdAndStatus(@Param("userId") Long userId, @Param("status") RewardStatus status);

    /**
     * Sum total points earned by user
     */
    @Query("SELECT COALESCE(SUM(r.points), 0) FROM Reward r WHERE r.user.id = :userId AND r.points > 0")
    BigDecimal sumTotalPointsEarned(@Param("userId") Long userId);

    /**
     * Sum total points redeemed by user
     */
    @Query("SELECT COALESCE(SUM(ABS(r.points)), 0) FROM Reward r WHERE r.user.id = :userId AND r.points < 0")
    BigDecimal sumTotalPointsRedeemed(@Param("userId") Long userId);

    /**
     * Count rewards by user
     */
    long countByUserId(Long userId);

    /**
     * Find expired rewards
     */
    @Query("SELECT r FROM Reward r WHERE r.expiresAt IS NOT NULL AND r.expiresAt < :now AND r.status = 'ACTIVE'")
    List<Reward> findExpiredRewards(@Param("now") LocalDateTime now);

    /**
     * Find rewards by booking ID
     */
    List<Reward> findByBookingId(Long bookingId);

    /**
     * Find rewards expiring soon
     */
    @Query("SELECT r FROM Reward r WHERE r.expiresAt IS NOT NULL " +
           "AND r.expiresAt BETWEEN :now AND :expiryThreshold AND r.status = 'ACTIVE'")
    List<Reward> findRewardsExpiringSoon(@Param("now") LocalDateTime now, 
                                        @Param("expiryThreshold") LocalDateTime expiryThreshold);

    /**
     * Get reward statistics
     */
    @Query("SELECT " +
           "COUNT(r) as totalRewards, " +
           "SUM(CASE WHEN r.status = 'ACTIVE' THEN 1 ELSE 0 END) as activeRewards, " +
           "SUM(CASE WHEN r.status = 'REDEEMED' THEN 1 ELSE 0 END) as redeemedRewards, " +
           "SUM(r.points) as totalPointsIssued " +
           "FROM Reward r WHERE r.createdAt >= :startDate")
    Object[] getRewardStatistics(@Param("startDate") LocalDateTime startDate);

    /**
     * Find top reward earners
     */
    @Query("SELECT r.user, SUM(r.points) as totalPoints FROM Reward r " +
           "WHERE r.points > 0 AND r.createdAt >= :startDate " +
           "GROUP BY r.user ORDER BY totalPoints DESC")
    List<Object[]> findTopRewardEarners(@Param("startDate") LocalDateTime startDate, Pageable pageable);

    /**
     * Find users with high point balances
     */
    @Query("SELECT r.user, SUM(r.points) as pointBalance FROM Reward r " +
           "WHERE r.status = 'ACTIVE' " +
           "GROUP BY r.user HAVING SUM(r.points) > :threshold " +
           "ORDER BY pointBalance DESC")
    List<Object[]> findUsersWithHighPointBalances(@Param("threshold") BigDecimal threshold);

    /**
     * Get reward usage by type
     */
    @Query("SELECT r.type, COUNT(r) as usageCount FROM Reward r " +
           "WHERE r.status = 'REDEEMED' AND r.redeemedAt >= :startDate " +
           "GROUP BY r.type ORDER BY usageCount DESC")
    List<Object[]> getRewardUsageByType(@Param("startDate") LocalDateTime startDate);
}
