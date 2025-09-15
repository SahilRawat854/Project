package com.bikerental.repository;

import com.bikerental.model.Dispute;
import com.bikerental.model.enums.DisputeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for Dispute entity operations.
 */
@Repository
public interface DisputeRepository extends JpaRepository<Dispute, Long> {

    /**
     * Find disputes by user
     */
    Page<Dispute> findByUserId(Long userId, Pageable pageable);

    /**
     * Find disputes by booking
     */
    Page<Dispute> findByBookingId(Long bookingId, Pageable pageable);

    /**
     * Find disputes by status
     */
    Page<Dispute> findByStatus(DisputeStatus status, Pageable pageable);

    /**
     * Check if dispute exists for booking
     */
    boolean existsByBookingId(Long bookingId);

    /**
     * Count disputes by status
     */
    long countByStatus(DisputeStatus status);

    /**
     * Find disputes resolved by user
     */
    Page<Dispute> findByResolvedBy(Long resolvedBy, Pageable pageable);

    /**
     * Find unresolved disputes older than specified time
     */
    @Query("SELECT d FROM Dispute d WHERE d.status IN ('OPEN', 'IN_REVIEW') AND d.createdAt < :cutoffTime")
    List<Dispute> findUnresolvedDisputesOlderThan(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * Find disputes requiring escalation
     */
    @Query("SELECT d FROM Dispute d WHERE d.status = 'IN_REVIEW' " +
           "AND d.createdAt < :escalationTime AND d.escalatedAt IS NULL")
    List<Dispute> findDisputesRequiringEscalation(@Param("escalationTime") LocalDateTime escalationTime);

    /**
     * Get dispute statistics
     */
    @Query("SELECT " +
           "COUNT(d) as totalDisputes, " +
           "SUM(CASE WHEN d.status = 'RESOLVED' THEN 1 ELSE 0 END) as resolvedDisputes, " +
           "SUM(CASE WHEN d.status = 'OPEN' THEN 1 ELSE 0 END) as openDisputes, " +
           "AVG(TIMESTAMPDIFF(HOUR, d.createdAt, d.resolvedAt)) as avgResolutionTimeHours " +
           "FROM Dispute d WHERE d.createdAt >= :startDate")
    Object[] getDisputeStatistics(@Param("startDate") LocalDateTime startDate);

    /**
     * Find disputes by date range
     */
    @Query("SELECT d FROM Dispute d WHERE d.createdAt >= :startDate AND d.createdAt <= :endDate")
    List<Dispute> findDisputesInDateRange(@Param("startDate") LocalDateTime startDate, 
                                         @Param("endDate") LocalDateTime endDate);

    /**
     * Find recent disputes
     */
    @Query("SELECT d FROM Dispute d ORDER BY d.createdAt DESC")
    List<Dispute> findRecentDisputes(Pageable pageable);
}
