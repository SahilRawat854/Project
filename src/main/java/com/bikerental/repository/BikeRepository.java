package com.bikerental.repository;

import com.bikerental.model.Bike;
import com.bikerental.model.enums.BikeStatus;
import com.bikerental.model.enums.BikeType;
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
 * Repository interface for Bike entity operations.
 * Provides custom queries for bike management and availability checking.
 */
@Repository
public interface BikeRepository extends JpaRepository<Bike, Long> {

    /**
     * Find bike by registration number
     */
    Optional<Bike> findByRegistrationNo(String registrationNo);

    /**
     * Check if registration number exists
     */
    boolean existsByRegistrationNo(String registrationNo);

    /**
     * Find bikes by status
     */
    Page<Bike> findByStatus(BikeStatus status, Pageable pageable);

    /**
     * Find available bikes
     */
    @Query("SELECT b FROM Bike b WHERE b.status = 'AVAILABLE' AND b.isActive = true")
    Page<Bike> findAvailableBikes(Pageable pageable);

    /**
     * Find bikes by type
     */
    Page<Bike> findByType(BikeType type, Pageable pageable);

    /**
     * Find bikes by owner
     */
    Page<Bike> findByOwnerId(Long ownerId, Pageable pageable);

    /**
     * Find company-owned bikes (owner is null)
     */
    @Query("SELECT b FROM Bike b WHERE b.owner IS NULL")
    Page<Bike> findCompanyOwnedBikes(Pageable pageable);

    /**
     * Find peer-to-peer bikes
     */
    Page<Bike> findByIsPeerToPeerTrue(Pageable pageable);

    /**
     * Find bikes within a geographical radius
     */
    @Query("SELECT b FROM Bike b WHERE " +
           "SQRT(POWER(111.111 * (b.locationLat - :lat), 2) + " +
           "POWER(111.111 * (:lng - b.locationLng) * COS(b.locationLat / 57.3), 2)) <= :radiusKm " +
           "AND b.status = 'AVAILABLE' AND b.isActive = true")
    List<Bike> findBikesWithinRadius(
        @Param("lat") BigDecimal latitude,
        @Param("lng") BigDecimal longitude,
        @Param("radiusKm") Double radiusKm
    );

    /**
     * Find available bikes within a geographical radius
     */
    @Query("SELECT b FROM Bike b WHERE " +
           "SQRT(POWER(111.111 * (b.locationLat - :lat), 2) + " +
           "POWER(111.111 * (:lng - b.locationLng) * COS(b.locationLat / 57.3), 2)) <= :radiusKm " +
           "AND b.status = 'AVAILABLE' AND b.isActive = true")
    Page<Bike> findAvailableBikesWithinRadius(
        @Param("lat") BigDecimal latitude,
        @Param("lng") BigDecimal longitude,
        @Param("radiusKm") Double radiusKm,
        Pageable pageable
    );

    /**
     * Find bikes by price range
     */
    @Query("SELECT b FROM Bike b WHERE b.basePriceHourly BETWEEN :minPrice AND :maxPrice AND b.isActive = true")
    Page<Bike> findByPriceRange(
        @Param("minPrice") BigDecimal minPrice,
        @Param("maxPrice") BigDecimal maxPrice,
        Pageable pageable
    );

    /**
     * Find bikes that need service
     */
    @Query("SELECT b FROM Bike b WHERE b.nextServiceDue IS NOT NULL AND b.odometer >= b.nextServiceDue")
    List<Bike> findBikesNeedingService();

    /**
     * Find bikes with high odometer reading
     */
    @Query("SELECT b FROM Bike b WHERE b.odometer > :odometerThreshold")
    List<Bike> findBikesWithHighOdometer(@Param("odometerThreshold") Integer odometerThreshold);

    /**
     * Find bikes available for a specific time period
     */
    @Query("SELECT b FROM Bike b WHERE b.status = 'AVAILABLE' AND b.isActive = true AND " +
           "b.id NOT IN (" +
           "SELECT bk.bike.id FROM Booking bk WHERE " +
           "bk.status IN ('CONFIRMED', 'ACTIVE') AND " +
           "((bk.startTime <= :endTime AND bk.endTime >= :startTime))" +
           ")")
    List<Bike> findAvailableBikesForPeriod(
        @Param("startTime") LocalDateTime startTime,
        @Param("endTime") LocalDateTime endTime
    );

    /**
     * Find bikes by make and model
     */
    @Query("SELECT b FROM Bike b WHERE LOWER(b.make) LIKE LOWER(CONCAT('%', :make, '%')) " +
           "AND LOWER(b.model) LIKE LOWER(CONCAT('%', :model, '%'))")
    Page<Bike> findByMakeAndModel(
        @Param("make") String make,
        @Param("model") String model,
        Pageable pageable
    );

    /**
     * Search bikes by various criteria
     */
    @Query("SELECT b FROM Bike b WHERE " +
           "(LOWER(b.make) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.model) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.description) LIKE LOWER(CONCAT('%', :searchTerm, '%'))) AND " +
           "b.isActive = true")
    Page<Bike> searchBikes(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Count bikes by status
     */
    long countByStatus(BikeStatus status);

    /**
     * Count bikes by type
     */
    long countByType(BikeType type);

    /**
     * Count active bikes
     */
    long countByIsActiveTrue();

    /**
     * Count available bikes
     */
    @Query("SELECT COUNT(b) FROM Bike b WHERE b.status = 'AVAILABLE' AND b.isActive = true")
    long countAvailableBikes();

    /**
     * Get bikes with highest earnings
     */
    @Query("SELECT b, SUM(bk.totalAmount) as totalEarnings FROM Bike b " +
           "LEFT JOIN b.bookings bk WHERE bk.status = 'COMPLETED' " +
           "GROUP BY b ORDER BY totalEarnings DESC")
    List<Object[]> findBikesWithHighestEarnings(Pageable pageable);

    /**
     * Get bike utilization statistics
     */
    @Query("SELECT b, COUNT(bk) as bookingCount, " +
           "AVG(bk.totalAmount) as avgBookingValue, " +
           "SUM(bk.totalAmount) as totalEarnings " +
           "FROM Bike b LEFT JOIN b.bookings bk " +
           "WHERE bk.status = 'COMPLETED' AND bk.actualStartTime >= :startDate " +
           "GROUP BY b")
    List<Object[]> getBikeUtilizationStats(@Param("startDate") LocalDateTime startDate);

    /**
     * Find bikes with addon availability
     */
    @Query("SELECT b FROM Bike b WHERE " +
           "(:needsHelmet = false OR b.helmetAvailable = true) AND " +
           "(:needsNavigation = false OR b.navigationDeviceAvailable = true) AND " +
           "(:needsInsurance = false OR b.insuranceAvailable = true) AND " +
           "b.status = 'AVAILABLE' AND b.isActive = true")
    List<Bike> findBikesWithAddons(
        @Param("needsHelmet") Boolean needsHelmet,
        @Param("needsNavigation") Boolean needsNavigation,
        @Param("needsInsurance") Boolean needsInsurance
    );

    /**
     * Find bikes by year range
     */
    @Query("SELECT b FROM Bike b WHERE b.year BETWEEN :startYear AND :endYear AND b.isActive = true")
    Page<Bike> findByYearRange(
        @Param("startYear") Integer startYear,
        @Param("endYear") Integer endYear,
        Pageable pageable
    );

    /**
     * Find bikes with low battery (for electric bikes)
     */
    @Query("SELECT DISTINCT b FROM Bike b JOIN b.bookings bk JOIN bk.telemetryData td " +
           "WHERE b.type = 'ELECTRIC' AND td.batteryLevel IS NOT NULL AND td.batteryLevel < :threshold " +
           "AND bk.status = 'ACTIVE'")
    List<Bike> findElectricBikesWithLowBattery(@Param("threshold") Integer threshold);

    /**
     * Get popular bike models
     */
    @Query("SELECT b.make, b.model, COUNT(bk) as bookingCount " +
           "FROM Bike b LEFT JOIN b.bookings bk " +
           "WHERE bk.status = 'COMPLETED' " +
           "GROUP BY b.make, b.model " +
           "ORDER BY bookingCount DESC")
    List<Object[]> getPopularBikeModels(Pageable pageable);

    /**
     * Count bikes by status (multiple statuses)
     */
    @Query("SELECT COUNT(b) FROM Bike b WHERE b.status IN :statuses")
    long countByStatusIn(@Param("statuses") List<String> statuses);

    /**
     * Get bike type distribution
     */
    @Query("SELECT b.type, COUNT(b) as bikeCount FROM Bike b " +
           "GROUP BY b.type ORDER BY bikeCount DESC")
    List<Object[]> getBikeTypeDistribution();
}
