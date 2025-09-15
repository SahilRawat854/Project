package com.bikerental.service;

import com.bikerental.model.Bike;
import com.bikerental.model.User;
import com.bikerental.model.enums.BikeStatus;
import com.bikerental.model.enums.BikeType;
import com.bikerental.repository.BikeRepository;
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
import java.util.Optional;

/**
 * Service class for Bike entity operations.
 * Handles bike management, availability checking, and maintenance scheduling.
 */
@Service
@Transactional
public class BikeService {
    private static final Logger logger = LoggerFactory.getLogger(BikeService.class);

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Create a new bike
     */
    public Bike createBike(String model, String make, Integer year, String registrationNo,
                          BikeType type, BigDecimal locationLat, BigDecimal locationLng,
                          String locationAddress, BigDecimal basePriceHourly,
                          BigDecimal basePriceDaily, BigDecimal basePriceMonthly,
                          String description, Long ownerId) {
        logger.info("Creating new bike with registration: {}", registrationNo);

        // Check if registration number already exists
        if (bikeRepository.existsByRegistrationNo(registrationNo)) {
            throw new RuntimeException("Registration number already exists: " + registrationNo);
        }

        Bike bike = new Bike();
        bike.setModel(model);
        bike.setMake(make);
        bike.setYear(year);
        bike.setRegistrationNo(registrationNo);
        bike.setType(type);
        bike.setLocationLat(locationLat);
        bike.setLocationLng(locationLng);
        bike.setLocationAddress(locationAddress);
        bike.setBasePriceHourly(basePriceHourly);
        bike.setBasePriceDaily(basePriceDaily);
        bike.setBasePriceMonthly(basePriceMonthly);
        bike.setDescription(description);
        bike.setStatus(BikeStatus.AVAILABLE);
        bike.setIsActive(true);

        // Set owner if provided (for peer-to-peer bikes)
        if (ownerId != null) {
            User owner = userRepository.findById(ownerId)
                    .orElseThrow(() -> new RuntimeException("Owner not found: " + ownerId));
            bike.setOwner(owner);
            bike.setIsPeerToPeer(true);
        }

        // Set service due based on bike type
        bike.setNextServiceDue(bike.getOdometer() + type.getServiceInterval());

        Bike savedBike = bikeRepository.save(bike);
        logger.info("Bike created successfully with ID: {}", savedBike.getId());

        return savedBike;
    }

    /**
     * Update bike details
     */
    public Bike updateBike(Long bikeId, String model, String make, Integer year,
                          BikeType type, BigDecimal locationLat, BigDecimal locationLng,
                          String locationAddress, BigDecimal basePriceHourly,
                          BigDecimal basePriceDaily, BigDecimal basePriceMonthly,
                          String description) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        bike.setModel(model);
        bike.setMake(make);
        bike.setYear(year);
        bike.setType(type);
        bike.setLocationLat(locationLat);
        bike.setLocationLng(locationLng);
        bike.setLocationAddress(locationAddress);
        bike.setBasePriceHourly(basePriceHourly);
        bike.setBasePriceDaily(basePriceDaily);
        bike.setBasePriceMonthly(basePriceMonthly);
        bike.setDescription(description);

        Bike savedBike = bikeRepository.save(bike);
        logger.info("Bike updated successfully: {}", bikeId);

        return savedBike;
    }

    /**
     * Find bike by ID
     */
    @Transactional(readOnly = true)
    public Optional<Bike> findById(Long id) {
        return bikeRepository.findById(id);
    }

    /**
     * Find bike by registration number
     */
    @Transactional(readOnly = true)
    public Optional<Bike> findByRegistrationNo(String registrationNo) {
        return bikeRepository.findByRegistrationNo(registrationNo);
    }

    /**
     * Get available bikes
     */
    @Transactional(readOnly = true)
    public Page<Bike> getAvailableBikes(Pageable pageable) {
        return bikeRepository.findAvailableBikes(pageable);
    }

    /**
     * Find available bikes within radius
     */
    @Transactional(readOnly = true)
    public List<Bike> findBikesWithinRadius(BigDecimal latitude, BigDecimal longitude, Double radiusKm) {
        return bikeRepository.findBikesWithinRadius(latitude, longitude, radiusKm);
    }

    /**
     * Find available bikes within radius with pagination
     */
    @Transactional(readOnly = true)
    public Page<Bike> findAvailableBikesWithinRadius(BigDecimal latitude, BigDecimal longitude, 
                                                    Double radiusKm, Pageable pageable) {
        return bikeRepository.findAvailableBikesWithinRadius(latitude, longitude, radiusKm, pageable);
    }

    /**
     * Find bikes by type
     */
    @Transactional(readOnly = true)
    public Page<Bike> getBikesByType(BikeType type, Pageable pageable) {
        return bikeRepository.findByType(type, pageable);
    }

    /**
     * Find bikes by price range
     */
    @Transactional(readOnly = true)
    public Page<Bike> getBikesByPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {
        return bikeRepository.findByPriceRange(minPrice, maxPrice, pageable);
    }

    /**
     * Search bikes
     */
    @Transactional(readOnly = true)
    public Page<Bike> searchBikes(String searchTerm, Pageable pageable) {
        return bikeRepository.searchBikes(searchTerm, pageable);
    }

    /**
     * Get all bikes
     */
    @Transactional(readOnly = true)
    public Page<Bike> getAllBikes(Pageable pageable) {
        return bikeRepository.findAll(pageable);
    }

    /**
     * Get bikes by owner
     */
    @Transactional(readOnly = true)
    public Page<Bike> getBikesByOwner(Long ownerId, Pageable pageable) {
        return bikeRepository.findByOwnerId(ownerId, pageable);
    }

    /**
     * Get company-owned bikes
     */
    @Transactional(readOnly = true)
    public Page<Bike> getCompanyOwnedBikes(Pageable pageable) {
        return bikeRepository.findCompanyOwnedBikes(pageable);
    }

    /**
     * Check bike availability for a time period
     */
    @Transactional(readOnly = true)
    public boolean isBikeAvailable(Long bikeId, LocalDateTime startTime, LocalDateTime endTime) {
        Optional<Bike> bikeOpt = bikeRepository.findById(bikeId);
        if (bikeOpt.isEmpty()) {
            return false;
        }

        Bike bike = bikeOpt.get();
        if (!bike.isAvailable()) {
            return false;
        }

        // Check for conflicting bookings
        List<com.bikerental.model.Booking> conflictingBookings = 
            bikeRepository.findById(bikeId)
                .map(b -> b.getBookings().stream()
                    .filter(booking -> 
                        (booking.getStatus() == com.bikerental.model.enums.BookingStatus.CONFIRMED ||
                         booking.getStatus() == com.bikerental.model.enums.BookingStatus.ACTIVE) &&
                        ((booking.getStartTime().isBefore(endTime) || booking.getStartTime().isEqual(endTime)) &&
                         (booking.getEndTime().isAfter(startTime) || booking.getEndTime().isEqual(startTime))))
                    .toList())
                .orElse(List.of());

        return conflictingBookings.isEmpty();
    }

    /**
     * Find available bikes for a specific time period
     */
    @Transactional(readOnly = true)
    public List<Bike> findAvailableBikesForPeriod(LocalDateTime startTime, LocalDateTime endTime) {
        return bikeRepository.findAvailableBikesForPeriod(startTime, endTime);
    }

    /**
     * Update bike status
     */
    public void updateBikeStatus(Long bikeId, BikeStatus status) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        BikeStatus oldStatus = bike.getStatus();
        bike.setStatus(status);
        bikeRepository.save(bike);

        logger.info("Bike {} status changed from {} to {}", bikeId, oldStatus, status);
    }

    /**
     * Update bike location
     */
    public void updateBikeLocation(Long bikeId, BigDecimal latitude, BigDecimal longitude, String address) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        bike.setLocationLat(latitude);
        bike.setLocationLng(longitude);
        bike.setLocationAddress(address);

        bikeRepository.save(bike);
        logger.info("Bike {} location updated", bikeId);
    }

    /**
     * Update bike odometer
     */
    public void updateBikeOdometer(Long bikeId, Integer newOdometer) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        if (newOdometer < bike.getOdometer()) {
            throw new RuntimeException("New odometer reading cannot be less than current reading");
        }

        bike.setOdometer(newOdometer);
        bikeRepository.save(bike);

        logger.info("Bike {} odometer updated to {}", bikeId, newOdometer);

        // Check if service is due
        if (bike.needsService()) {
            logger.warn("Bike {} needs service - odometer: {}, service due at: {}", 
                       bikeId, newOdometer, bike.getNextServiceDue());
        }
    }

    /**
     * Get bikes needing service
     */
    @Transactional(readOnly = true)
    public List<Bike> getBikesNeedingService() {
        return bikeRepository.findBikesNeedingService();
    }

    /**
     * Schedule service for a bike
     */
    public void scheduleService(Long bikeId, Integer serviceOdometer) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        bike.setNextServiceDue(serviceOdometer);
        bikeRepository.save(bike);

        logger.info("Service scheduled for bike {} at {} km", bikeId, serviceOdometer);
    }

    /**
     * Activate/deactivate bike
     */
    public void setBikeActive(Long bikeId, boolean active) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        bike.setIsActive(active);
        if (!active) {
            bike.setStatus(BikeStatus.OUT_OF_SERVICE);
        } else if (bike.getStatus() == BikeStatus.OUT_OF_SERVICE) {
            bike.setStatus(BikeStatus.AVAILABLE);
        }

        bikeRepository.save(bike);
        logger.info("Bike {} {}", bikeId, active ? "activated" : "deactivated");
    }

    /**
     * Delete bike
     */
    public void deleteBike(Long bikeId) {
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        // Check if bike has active bookings
        boolean hasActiveBookings = bike.getBookings().stream()
                .anyMatch(booking -> 
                    booking.getStatus() == com.bikerental.model.enums.BookingStatus.ACTIVE ||
                    booking.getStatus() == com.bikerental.model.enums.BookingStatus.CONFIRMED);

        if (hasActiveBookings) {
            throw new RuntimeException("Cannot delete bike with active bookings");
        }

        bikeRepository.delete(bike);
        logger.info("Bike {} deleted", bikeId);
    }

    /**
     * Get bike statistics
     */
    @Transactional(readOnly = true)
    public BikeStatistics getBikeStatistics() {
        long totalBikes = bikeRepository.count();
        long availableBikes = bikeRepository.countAvailableBikes();
        long activeBikes = bikeRepository.countByIsActiveTrue();

        return new BikeStatistics(totalBikes, availableBikes, activeBikes);
    }

    /**
     * Get bikes with high earnings
     */
    @Transactional(readOnly = true)
    public List<Object[]> getBikesWithHighestEarnings(Pageable pageable) {
        return bikeRepository.findBikesWithHighestEarnings(pageable);
    }

    /**
     * Get bike utilization statistics
     */
    @Transactional(readOnly = true)
    public List<Object[]> getBikeUtilizationStats(LocalDateTime startDate) {
        return bikeRepository.getBikeUtilizationStats(startDate);
    }

    /**
     * Find bikes with specific addons
     */
    @Transactional(readOnly = true)
    public List<Bike> findBikesWithAddons(Boolean needsHelmet, Boolean needsNavigation, Boolean needsInsurance) {
        return bikeRepository.findBikesWithAddons(needsHelmet, needsNavigation, needsInsurance);
    }

    /**
     * Bike statistics data class
     */
    public static class BikeStatistics {
        private final long totalBikes;
        private final long availableBikes;
        private final long activeBikes;

        public BikeStatistics(long totalBikes, long availableBikes, long activeBikes) {
            this.totalBikes = totalBikes;
            this.availableBikes = availableBikes;
            this.activeBikes = activeBikes;
        }

        // Getters
        public long getTotalBikes() { return totalBikes; }
        public long getAvailableBikes() { return availableBikes; }
        public long getActiveBikes() { return activeBikes; }
        public double getUtilizationRate() { 
            return totalBikes > 0 ? (double)(totalBikes - availableBikes) / totalBikes * 100 : 0;
        }
    }
}
