package com.bikerental.repository;

import com.bikerental.model.Booking;
import com.bikerental.model.enums.BookingStatus;
import com.bikerental.model.enums.BookingType;
import com.bikerental.model.enums.PaymentStatus;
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
 * Repository interface for Booking entity operations.
 * Provides custom queries for booking management and analytics.
 */
@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    /**
     * Find bookings by user
     */
    Page<Booking> findByUserId(Long userId, Pageable pageable);

    /**
     * Count bookings by user
     */
    long countByUserId(Long userId);

    /**
     * Find bookings by bike
     */
    Page<Booking> findByBikeId(Long bikeId, Pageable pageable);

    /**
     * Find bookings by status
     */
    Page<Booking> findByStatus(BookingStatus status, Pageable pageable);

    /**
     * Find bookings by type
     */
    Page<Booking> findByType(BookingType type, Pageable pageable);

    /**
     * Find bookings by payment status
     */
    Page<Booking> findByPaymentStatus(PaymentStatus paymentStatus, Pageable pageable);

    /**
     * Find user's active bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status = 'ACTIVE'")
    List<Booking> findActiveBookingsByUser(@Param("userId") Long userId);

    /**
     * Find user's upcoming bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status IN ('CONFIRMED', 'PENDING') " +
           "AND b.startTime > :now ORDER BY b.startTime ASC")
    List<Booking> findUpcomingBookingsByUser(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    /**
     * Find user's booking history
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId AND b.status IN ('COMPLETED', 'CANCELLED') " +
           "ORDER BY b.createdAt DESC")
    Page<Booking> findBookingHistoryByUser(@Param("userId") Long userId, Pageable pageable);

    /**
     * Find bookings that need handoff
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'CONFIRMED' AND b.handoffComplete = false " +
           "AND b.startTime <= :now")
    List<Booking> findBookingsNeedingHandoff(@Param("now") LocalDateTime now);

    /**
     * Find bookings that need return processing
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'ACTIVE' AND b.endTime <= :now")
    List<Booking> findBookingsNeedingReturn(@Param("now") LocalDateTime now);

    /**
     * Find overdue bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'ACTIVE' AND b.endTime < :cutoffTime")
    List<Booking> findOverdueBookings(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find bookings with pending payments
     */
    @Query("SELECT b FROM Booking b WHERE b.paymentStatus = 'PENDING' AND b.createdAt < :cutoffTime")
    List<Booking> findBookingsWithPendingPayments(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Check for bike availability conflicts
     */
    @Query("SELECT b FROM Booking b WHERE b.bike.id = :bikeId AND b.status IN ('CONFIRMED', 'ACTIVE') " +
           "AND ((b.startTime <= :endTime AND b.endTime >= :startTime))")
    List<Booking> findConflictingBookings(
        @Param("bikeId") Long bikeId,
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * Find bookings in a date range
     */
    @Query("SELECT b FROM Booking b WHERE b.startTime >= :startDate AND b.startTime <= :endDate")
    List<Booking> findBookingsInDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Find bookings by user and date range
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
           "AND b.startTime >= :startDate AND b.startTime <= :endDate")
    List<Booking> findUserBookingsInDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Count bookings by status
     */
    long countByStatus(BookingStatus status);

    /**
     * Count bookings by type
     */
    long countByType(BookingType type);

    /**
     * Count user's completed bookings
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.user.id = :userId AND b.status = 'COMPLETED'")
    long countCompletedBookingsByUser(@Param("userId") Long userId);

    /**
     * Get revenue by date range
     */
    @Query("SELECT SUM(b.totalAmount) FROM Booking b WHERE b.status = 'COMPLETED' " +
           "AND b.actualEndTime >= :startDate AND b.actualEndTime <= :endDate")
    BigDecimal getTotalRevenueInDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Get booking statistics
     */
    @Query("SELECT " +
           "COUNT(b) as totalBookings, " +
           "SUM(CASE WHEN b.status = 'COMPLETED' THEN 1 ELSE 0 END) as completedBookings, " +
           "SUM(CASE WHEN b.status = 'ACTIVE' THEN 1 ELSE 0 END) as activeBookings, " +
           "SUM(CASE WHEN b.status = 'CANCELLED' THEN 1 ELSE 0 END) as cancelledBookings, " +
           "AVG(b.totalAmount) as avgBookingValue " +
           "FROM Booking b WHERE b.createdAt >= :startDate")
    Object[] getBookingStatistics(@Param("startDate") LocalDateTime startDate);

    /**
     * Get daily booking counts
     */
    @Query("SELECT DATE(b.createdAt) as bookingDate, COUNT(b) as bookingCount " +
           "FROM Booking b WHERE b.createdAt >= :startDate " +
           "GROUP BY DATE(b.createdAt) ORDER BY bookingDate DESC")
    List<Object[]> getDailyBookingCounts(@Param("startDate") LocalDateTime startDate);

    /**
     * Get popular booking times
     */
    @Query("SELECT HOUR(b.startTime) as hour, COUNT(b) as bookingCount " +
           "FROM Booking b WHERE b.status = 'COMPLETED' " +
           "GROUP BY HOUR(b.startTime) ORDER BY bookingCount DESC")
    List<Object[]> getPopularBookingTimes();

    /**
     * Find bookings with speed violations
     */
    @Query("SELECT b FROM Booking b WHERE b.speedViolations > 0")
    List<Booking> findBookingsWithSpeedViolations();

    /**
     * Find subscription bookings for auto-renewal
     */
    @Query("SELECT b FROM Booking b WHERE b.type = 'SUBSCRIPTION' AND b.autoRenew = true " +
           "AND b.endTime <= :renewalDate AND b.status = 'ACTIVE'")
    List<Booking> findSubscriptionBookingsForRenewal(@Param("renewalDate") LocalDateTime renewalDate);

    /**
     * Find delivery bookings
     */
    @Query("SELECT b FROM Booking b WHERE b.isDelivery = true")
    Page<Booking> findDeliveryBookings(Pageable pageable);

    /**
     * Find delivery bookings by status
     */
    @Query("SELECT b FROM Booking b WHERE b.isDelivery = true AND b.status = :status")
    List<Booking> findDeliveryBookingsByStatus(@Param("status") BookingStatus status);

    /**
     * Find bookings with damage reported
     */
    @Query("SELECT b FROM Booking b WHERE b.damageReported = true")
    List<Booking> findBookingsWithDamage();

    /**
     * Get bike utilization rate
     */
    @Query("SELECT bk.bike.id, COUNT(bk) as bookingCount, " +
           "SUM(CASE WHEN bk.status = 'COMPLETED' THEN " +
           "TIMESTAMPDIFF(HOUR, bk.actualStartTime, bk.actualEndTime) ELSE 0 END) as totalHours " +
           "FROM Booking bk " +
           "WHERE bk.actualStartTime >= :startDate " +
           "GROUP BY bk.bike.id")
    List<Object[]> getBikeUtilizationRate(@Param("startDate") LocalDateTime startDate);

    /**
     * Find bookings by subscription ID
     */
    List<Booking> findBySubscriptionId(String subscriptionId);

    /**
     * Find recent bookings for a user
     */
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId " +
           "ORDER BY b.createdAt DESC")
    List<Booking> findRecentBookingsByUser(@Param("userId") Long userId, Pageable pageable);

    /**
     * Find bookings requiring follow-up
     */
    @Query("SELECT b FROM Booking b WHERE b.status = 'COMPLETED' " +
           "AND b.actualEndTime < :cutoffTime AND b.damageReported = false " +
           "AND NOT EXISTS (SELECT d FROM Dispute d WHERE d.booking = b)")
    List<Booking> findBookingsRequiringFollowUp(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Get average booking duration by type
     */
    @Query("SELECT b.type, AVG(TIMESTAMPDIFF(HOUR, b.actualStartTime, b.actualEndTime)) as avgDuration " +
           "FROM Booking b WHERE b.status = 'COMPLETED' AND b.actualStartTime IS NOT NULL " +
           "AND b.actualEndTime IS NOT NULL GROUP BY b.type")
    List<Object[]> getAverageBookingDurationByType();

    /**
     * Find bookings with extensions
     */
    @Query("SELECT b FROM Booking b WHERE b.extensionCount > 0")
    List<Booking> findBookingsWithExtensions();

    /**
     * Get revenue by bike
     */
    @Query("SELECT b.bike.id, SUM(b.totalAmount) as totalRevenue " +
           "FROM Booking b WHERE b.status = 'COMPLETED' " +
           "AND b.actualEndTime >= :startDate " +
           "GROUP BY b.bike.id ORDER BY totalRevenue DESC")
    List<Object[]> getRevenueByBike(@Param("startDate") LocalDateTime startDate);

    /**
     * Count bookings after date
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.createdAt >= :startDate")
    long countBookingsAfter(@Param("startDate") LocalDateTime startDate);

    /**
     * Count completed bookings after date
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'COMPLETED' AND b.actualEndTime >= :startDate")
    long countCompletedBookingsAfter(@Param("startDate") LocalDateTime startDate);

    /**
     * Count cancelled bookings after date
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'CANCELLED' AND b.createdAt >= :startDate")
    long countCancelledBookingsAfter(@Param("startDate") LocalDateTime startDate);

    /**
     * Count active bookings
     */
    @Query("SELECT COUNT(b) FROM Booking b WHERE b.status = 'ACTIVE'")
    long countActiveBookings();

    /**
     * Get popular time slots
     */
    @Query("SELECT HOUR(b.startTime) as timeSlot, COUNT(b) as bookingCount " +
           "FROM Booking b WHERE b.createdAt >= :startDate " +
           "GROUP BY HOUR(b.startTime) ORDER BY bookingCount DESC")
    List<Object[]> getPopularTimeSlots(@Param("startDate") LocalDateTime startDate);

    /**
     * Get booking type distribution
     */
    @Query("SELECT b.type, COUNT(b) as bookingCount " +
           "FROM Booking b WHERE b.createdAt >= :startDate " +
           "GROUP BY b.type ORDER BY bookingCount DESC")
    List<Object[]> getBookingTypeDistribution(@Param("startDate") LocalDateTime startDate);

    /**
     * Get top earning bikes
     */
    @Query("SELECT b.bike, SUM(b.totalAmount) as totalEarnings " +
           "FROM Booking b WHERE b.status = 'COMPLETED' AND b.actualEndTime >= :startDate " +
           "GROUP BY b.bike ORDER BY totalEarnings DESC")
    List<Object[]> getTopEarningBikes(@Param("startDate") LocalDateTime startDate, Pageable pageable);

    /**
     * Get most popular bikes
     */
    @Query("SELECT b.bike, COUNT(b) as bookingCount " +
           "FROM Booking b WHERE b.status = 'COMPLETED' AND b.actualEndTime >= :startDate " +
           "GROUP BY b.bike ORDER BY bookingCount DESC")
    List<Object[]> getMostPopularBikes(@Param("startDate") LocalDateTime startDate, Pageable pageable);

    /**
     * Get average rental duration
     */
    @Query("SELECT AVG(TIMESTAMPDIFF(HOUR, b.actualStartTime, b.actualEndTime)) " +
           "FROM Booking b WHERE b.status = 'COMPLETED' AND b.actualStartTime >= :startDate " +
           "AND b.actualStartTime IS NOT NULL AND b.actualEndTime IS NOT NULL")
    Double getAverageRentalDuration(@Param("startDate") LocalDateTime startDate);

    /**
     * Find recent bookings
     */
    @Query("SELECT b FROM Booking b ORDER BY b.createdAt DESC")
    List<Booking> findRecentBookings(Pageable pageable);
}
