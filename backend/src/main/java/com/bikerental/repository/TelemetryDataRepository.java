package com.bikerental.repository;

import com.bikerental.model.TelemetryData;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository interface for TelemetryData entity operations.
 */
@Repository
public interface TelemetryDataRepository extends JpaRepository<TelemetryData, Long> {

    /**
     * Find telemetry data by booking ID ordered by timestamp descending
     */
    List<TelemetryData> findByBookingIdOrderByTimestampDesc(Long bookingId);

    /**
     * Find telemetry data by booking ID ordered by timestamp ascending
     */
    List<TelemetryData> findByBookingIdOrderByTimestampAsc(Long bookingId);

    /**
     * Find telemetry data by booking ID within time range
     */
    List<TelemetryData> findByBookingIdAndTimestampBetween(Long bookingId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * Find speed violations for a booking
     */
    List<TelemetryData> findByBookingIdAndSpeedViolationTrue(Long bookingId);

    /**
     * Find telemetry data by booking ID with pagination
     */
    Page<TelemetryData> findByBookingId(Long bookingId, Pageable pageable);

    /**
     * Find latest telemetry for each active booking
     */
    @Query("SELECT t FROM TelemetryData t WHERE t.booking.id = :bookingId " +
           "AND t.timestamp = (SELECT MAX(t2.timestamp) FROM TelemetryData t2 WHERE t2.booking.id = :bookingId)")
    TelemetryData findLatestByBookingId(@Param("bookingId") Long bookingId);

    /**
     * Find telemetry data by device ID
     */
    List<TelemetryData> findByDeviceIdOrderByTimestampDesc(String deviceId);

    /**
     * Count speed violations for booking
     */
    long countByBookingIdAndSpeedViolationTrue(Long bookingId);

    /**
     * Find telemetry data with accuracy better than threshold
     */
    @Query("SELECT t FROM TelemetryData t WHERE t.booking.id = :bookingId " +
           "AND t.accuracy <= :accuracyThreshold ORDER BY t.timestamp DESC")
    List<TelemetryData> findAccurateTelemetryByBookingId(@Param("bookingId") Long bookingId, 
                                                        @Param("accuracyThreshold") Double accuracyThreshold);

    /**
     * Find recent telemetry data (last N minutes)
     */
    @Query("SELECT t FROM TelemetryData t WHERE t.booking.id = :bookingId " +
           "AND t.timestamp >= :since ORDER BY t.timestamp DESC")
    List<TelemetryData> findRecentTelemetryByBookingId(@Param("bookingId") Long bookingId, 
                                                      @Param("since") LocalDateTime since);

    /**
     * Delete old telemetry data (for cleanup)
     */
    void deleteByTimestampBefore(LocalDateTime cutoffTime);

    /**
     * Find all speed violations in time range
     */
    @Query("SELECT t FROM TelemetryData t WHERE t.speedViolation = true " +
           "AND t.timestamp BETWEEN :startTime AND :endTime ORDER BY t.timestamp DESC")
    List<TelemetryData> findSpeedViolationsInRange(@Param("startTime") LocalDateTime startTime, 
                                                   @Param("endTime") LocalDateTime endTime);

    /**
     * Get telemetry statistics for booking
     */
    @Query("SELECT COUNT(t), AVG(t.speed), MAX(t.speed), " +
           "COUNT(CASE WHEN t.speedViolation = true THEN 1 END) " +
           "FROM TelemetryData t WHERE t.booking.id = :bookingId")
    Object[] getTelemetryStatistics(@Param("bookingId") Long bookingId);

    /**
     * Find bookings with telemetry data in time range
     */
    @Query("SELECT DISTINCT t.booking.id FROM TelemetryData t " +
           "WHERE t.timestamp BETWEEN :startTime AND :endTime")
    List<Long> findBookingIdsWithTelemetryInRange(@Param("startTime") LocalDateTime startTime, 
                                                 @Param("endTime") LocalDateTime endTime);
}
