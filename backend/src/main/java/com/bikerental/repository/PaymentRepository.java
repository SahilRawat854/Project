package com.bikerental.repository;

import com.bikerental.model.Payment;
import com.bikerental.model.enums.PaymentStatus;
import com.bikerental.model.enums.PaymentType;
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
 * Repository interface for Payment entity operations.
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    /**
     * Find payments by booking
     */
    List<Payment> findByBookingId(Long bookingId);

    /**
     * Find payment by provider reference
     */
    Optional<Payment> findByProviderReference(String providerReference);

    /**
     * Find payments by status
     */
    Page<Payment> findByStatus(PaymentStatus status, Pageable pageable);

    /**
     * Find payments by type
     */
    Page<Payment> findByPaymentType(PaymentType paymentType, Pageable pageable);

    /**
     * Find payments by provider
     */
    Page<Payment> findByProvider(String provider, Pageable pageable);

    /**
     * Find successful payments for a booking
     */
    @Query("SELECT p FROM Payment p WHERE p.booking.id = :bookingId AND p.status = 'COMPLETED'")
    List<Payment> findSuccessfulPaymentsByBooking(@Param("bookingId") Long bookingId);

    /**
     * Find failed payments
     */
    @Query("SELECT p FROM Payment p WHERE p.status IN ('FAILED', 'CANCELLED')")
    List<Payment> findFailedPayments();

    /**
     * Find pending payments older than specified time
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'PENDING' AND p.createdAt < :cutoffTime")
    List<Payment> findStalePendingPayments(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find refundable payments
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'COMPLETED' AND p.refundedAmount < p.amount")
    List<Payment> findRefundablePayments();

    /**
     * Get total revenue in date range
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.status = 'COMPLETED' " +
           "AND p.createdAt >= :startDate AND p.createdAt <= :endDate")
    BigDecimal getTotalRevenueInDateRange(
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );

    /**
     * Get revenue by payment type
     */
    @Query("SELECT p.paymentType, SUM(p.amount) as totalAmount FROM Payment p " +
           "WHERE p.status = 'COMPLETED' AND p.createdAt >= :startDate " +
           "GROUP BY p.paymentType")
    List<Object[]> getRevenueByPaymentType(@Param("startDate") LocalDateTime startDate);

    /**
     * Get payment statistics
     */
    @Query("SELECT " +
           "COUNT(p) as totalPayments, " +
           "SUM(CASE WHEN p.status = 'COMPLETED' THEN 1 ELSE 0 END) as successfulPayments, " +
           "SUM(CASE WHEN p.status = 'FAILED' THEN 1 ELSE 0 END) as failedPayments, " +
           "AVG(p.amount) as avgPaymentAmount " +
           "FROM Payment p WHERE p.createdAt >= :startDate")
    Object[] getPaymentStatistics(@Param("startDate") LocalDateTime startDate);

    /**
     * Find payments by customer email
     */
    Page<Payment> findByCustomerEmail(String customerEmail, Pageable pageable);

    /**
     * Count payments by status
     */
    long countByStatus(PaymentStatus status);

    /**
     * Find disputed payments
     */
    @Query("SELECT p FROM Payment p WHERE p.status = 'DISPUTED'")
    List<Payment> findDisputedPayments();

    /**
     * Get total amount by user ID
     */
    @Query("SELECT SUM(p.amount) FROM Payment p WHERE p.booking.user.id = :userId AND p.status = 'COMPLETED'")
    BigDecimal getTotalAmountByUserId(@Param("userId") Long userId);

    /**
     * Get revenue statistics
     */
    @Query("SELECT " +
           "SUM(p.amount) as totalRevenue, " +
           "AVG(p.amount) as avgBookingValue, " +
           "SUM(p.refundedAmount) as totalRefunds, " +
           "(SUM(p.amount) - SUM(p.refundedAmount)) as netRevenue " +
           "FROM Payment p WHERE p.status = 'COMPLETED' AND p.createdAt >= :startDate")
    Object[] getRevenueStatistics(@Param("startDate") LocalDateTime startDate);

    /**
     * Get daily revenue
     */
    @Query("SELECT DATE(p.createdAt) as paymentDate, SUM(p.amount) as dailyRevenue " +
           "FROM Payment p WHERE p.status = 'COMPLETED' AND p.createdAt >= :startDate " +
           "GROUP BY DATE(p.createdAt) ORDER BY paymentDate DESC")
    List<Object[]> getDailyRevenue(@Param("startDate") LocalDateTime startDate);

    /**
     * Find recent payments
     */
    @Query("SELECT p FROM Payment p ORDER BY p.createdAt DESC")
    List<Payment> findRecentPayments(Pageable pageable);
}
