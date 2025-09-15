package com.bikerental.service;

import com.bikerental.model.Bike;
import com.bikerental.model.Booking;
import com.bikerental.model.User;
import com.bikerental.model.enums.BikeStatus;
import com.bikerental.model.enums.BookingStatus;
import com.bikerental.model.enums.BookingType;
import com.bikerental.model.enums.PaymentStatus;
import com.bikerental.repository.BikeRepository;
import com.bikerental.repository.BookingRepository;
import com.bikerental.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

/**
 * Service class for Booking entity operations.
 * Handles booking lifecycle, pricing, and business logic.
 */
@Service
@Transactional
public class BookingService {
    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BikeRepository bikeRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private BikeService bikeService;

    @Autowired
    private PricingService pricingService;

    @Autowired
    private NotificationService notificationService;

    @Value("${app.booking.auto-cancel-no-show-minutes:30}")
    private int autoCancelNoShowMinutes;

    @Value("${app.pricing.security-deposit:500.00}")
    private BigDecimal defaultSecurityDeposit;

    /**
     * Create a new booking
     */
    public Booking createBooking(Long userId, Long bikeId, LocalDateTime startTime, 
                               LocalDateTime endTime, BookingType type, 
                               boolean helmetIncluded, boolean navigationDeviceIncluded, 
                               boolean insuranceIncluded, String pickupLocation) {
        logger.info("Creating booking for user {} and bike {} from {} to {}", 
                   userId, bikeId, startTime, endTime);

        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found: " + userId));

        if (!user.canBook()) {
            throw new RuntimeException("User is not eligible to book. Please ensure your account is verified and active.");
        }

        // Validate bike
        Bike bike = bikeRepository.findById(bikeId)
                .orElseThrow(() -> new RuntimeException("Bike not found: " + bikeId));

        if (!bike.isAvailable()) {
            throw new RuntimeException("Bike is not available for booking");
        }

        // Check availability for the requested time period
        if (!bikeService.isBikeAvailable(bikeId, startTime, endTime)) {
            throw new RuntimeException("Bike is not available for the requested time period");
        }

        // Validate booking duration
        validateBookingDuration(type, startTime, endTime);

        // Calculate pricing
        BigDecimal totalAmount = pricingService.calculateBookingPrice(bike, type, startTime, endTime, 
                                                                    helmetIncluded, navigationDeviceIncluded, 
                                                                    insuranceIncluded);

        // Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setBike(bike);
        booking.setStartTime(startTime);
        booking.setEndTime(endTime);
        booking.setType(type);
        booking.setStatus(BookingStatus.PENDING);
        booking.setPaymentStatus(PaymentStatus.PENDING);
        booking.setTotalAmount(totalAmount);
        booking.setSecurityDeposit(defaultSecurityDeposit);
        booking.setHelmetIncluded(helmetIncluded);
        booking.setNavigationDeviceIncluded(navigationDeviceIncluded);
        booking.setInsuranceIncluded(insuranceIncluded);
        booking.setPickupLocation(pickupLocation);

        // Reserve the bike
        bikeService.updateBikeStatus(bikeId, BikeStatus.RESERVED);

        Booking savedBooking = bookingRepository.save(booking);
        logger.info("Booking created successfully with ID: {}", savedBooking.getId());

        // Send notification
        notificationService.sendBookingConfirmationNotification(user, savedBooking);

        return savedBooking;
    }

    /**
     * Confirm booking after successful payment
     */
    public void confirmBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new RuntimeException("Booking cannot be confirmed in current status: " + booking.getStatus());
        }

        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setPaymentStatus(PaymentStatus.COMPLETED);
        bookingRepository.save(booking);

        logger.info("Booking {} confirmed", bookingId);
        notificationService.sendBookingConfirmedNotification(booking.getUser(), booking);
    }

    /**
     * Start a booking (handoff process)
     */
    public void startBooking(Long bookingId, String handoffBy, String handoffNotes, Integer startOdometer) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Booking cannot be started in current status: " + booking.getStatus());
        }

        // Check if it's time to start
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(booking.getStartTime().minusMinutes(15))) {
            throw new RuntimeException("Booking cannot be started more than 15 minutes before scheduled time");
        }

        // Update booking
        booking.setStatus(BookingStatus.ACTIVE);
        booking.setActualStartTime(now);
        booking.setHandoffComplete(true);
        booking.setHandoffBy(handoffBy);
        booking.setHandoffNotes(handoffNotes);
        booking.setStartOdometer(startOdometer);

        // Update bike status
        bikeService.updateBikeStatus(booking.getBike().getId(), BikeStatus.RENTED);
        
        // Update bike odometer if provided
        if (startOdometer != null) {
            bikeService.updateBikeOdometer(booking.getBike().getId(), startOdometer);
        }

        bookingRepository.save(booking);
        logger.info("Booking {} started by {}", bookingId, handoffBy);

        notificationService.sendBookingStartedNotification(booking.getUser(), booking);
    }

    /**
     * End a booking (return process)
     */
    public void endBooking(Long bookingId, String returnBy, String returnNotes, 
                          Integer endOdometer, boolean damageReported, BigDecimal damageCost) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (booking.getStatus() != BookingStatus.ACTIVE) {
            throw new RuntimeException("Booking cannot be ended in current status: " + booking.getStatus());
        }

        LocalDateTime now = LocalDateTime.now();

        // Update booking
        booking.setStatus(BookingStatus.COMPLETED);
        booking.setActualEndTime(now);
        booking.setReturnComplete(true);
        booking.setReturnBy(returnBy);
        booking.setReturnNotes(returnNotes);
        booking.setEndOdometer(endOdometer);
        booking.setDamageReported(damageReported);
        booking.setDamageCost(damageCost != null ? damageCost : BigDecimal.ZERO);

        // Calculate any additional charges for overtime
        if (now.isAfter(booking.getEndTime())) {
            BigDecimal overtimeCharge = calculateOvertimeCharge(booking, now);
            booking.setTotalAmount(booking.getTotalAmount().add(overtimeCharge));
        }

        // Update bike status and odometer
        bikeService.updateBikeStatus(booking.getBike().getId(), BikeStatus.AVAILABLE);
        if (endOdometer != null) {
            bikeService.updateBikeOdometer(booking.getBike().getId(), endOdometer);
        }

        bookingRepository.save(booking);
        logger.info("Booking {} ended by {}", bookingId, returnBy);

        notificationService.sendBookingCompletedNotification(booking.getUser(), booking);
    }

    /**
     * Cancel a booking
     */
    public void cancelBooking(Long bookingId, String cancellationReason, Long cancelledBy) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (!booking.canBeCancelled()) {
            throw new RuntimeException("Booking cannot be cancelled in current status: " + booking.getStatus());
        }

        // Calculate cancellation fee based on timing
        BigDecimal cancellationFee = calculateCancellationFee(booking);
        BigDecimal refundAmount = booking.getTotalAmount().subtract(cancellationFee);

        booking.setStatus(BookingStatus.CANCELLED);
        booking.setCancellationReason(cancellationReason);
        booking.setCancellationFee(cancellationFee);
        booking.setRefundAmount(refundAmount);

        // Free up the bike
        bikeService.updateBikeStatus(booking.getBike().getId(), BikeStatus.AVAILABLE);

        bookingRepository.save(booking);
        logger.info("Booking {} cancelled. Reason: {}", bookingId, cancellationReason);

        notificationService.sendBookingCancelledNotification(booking.getUser(), booking);
    }

    /**
     * Extend a booking
     */
    public void extendBooking(Long bookingId, LocalDateTime newEndTime) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (!booking.canBeExtended()) {
            throw new RuntimeException("Booking cannot be extended in current status: " + booking.getStatus());
        }

        // Validate new end time
        if (newEndTime.isBefore(booking.getEndTime())) {
            throw new RuntimeException("New end time must be after current end time");
        }

        // Check availability for extended period
        if (!bikeService.isBikeAvailable(booking.getBike().getId(), booking.getEndTime(), newEndTime)) {
            throw new RuntimeException("Bike is not available for the extended period");
        }

        // Calculate extension fee
        BigDecimal extensionFee = pricingService.calculateExtensionPrice(booking, newEndTime);

        // Store original end time if this is the first extension
        if (booking.getOriginalEndTime() == null) {
            booking.setOriginalEndTime(booking.getEndTime());
        }

        booking.setEndTime(newEndTime);
        booking.setExtensionCount(booking.getExtensionCount() + 1);
        booking.setExtensionAmount(booking.getExtensionAmount().add(extensionFee));
        booking.setTotalAmount(booking.getTotalAmount().add(extensionFee));

        bookingRepository.save(booking);
        logger.info("Booking {} extended to {}. Extension fee: {}", bookingId, newEndTime, extensionFee);

        notificationService.sendBookingExtendedNotification(booking.getUser(), booking);
    }

    /**
     * Get user's bookings
     */
    @Transactional(readOnly = true)
    public Page<Booking> getUserBookings(Long userId, Pageable pageable) {
        return bookingRepository.findByUserId(userId, pageable);
    }

    /**
     * Get user's active bookings
     */
    @Transactional(readOnly = true)
    public List<Booking> getUserActiveBookings(Long userId) {
        return bookingRepository.findActiveBookingsByUser(userId);
    }

    /**
     * Get booking by ID
     */
    @Transactional(readOnly = true)
    public Optional<Booking> findById(Long id) {
        return bookingRepository.findById(id);
    }

    /**
     * Get bookings needing handoff
     */
    @Transactional(readOnly = true)
    public List<Booking> getBookingsNeedingHandoff() {
        return bookingRepository.findBookingsNeedingHandoff(LocalDateTime.now());
    }

    /**
     * Get bookings needing return
     */
    @Transactional(readOnly = true)
    public List<Booking> getBookingsNeedingReturn() {
        return bookingRepository.findBookingsNeedingReturn(LocalDateTime.now());
    }

    /**
     * Auto-cancel no-show bookings
     */
    @Transactional
    public void autoCancelNoShowBookings() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(autoCancelNoShowMinutes);
        List<Booking> noShowBookings = bookingRepository.findBookingsNeedingHandoff(LocalDateTime.now())
                .stream()
                .filter(booking -> booking.getStartTime().isBefore(cutoffTime))
                .toList();

        for (Booking booking : noShowBookings) {
            booking.setStatus(BookingStatus.NO_SHOW);
            booking.setCancellationReason("No-show: Customer did not arrive for pickup");
            booking.setCancellationFee(booking.getTotalAmount()); // Full charge for no-show
            booking.setRefundAmount(BigDecimal.ZERO);

            // Free up the bike
            bikeService.updateBikeStatus(booking.getBike().getId(), BikeStatus.AVAILABLE);

            bookingRepository.save(booking);
            logger.info("Auto-cancelled no-show booking: {}", booking.getId());

            notificationService.sendNoShowNotification(booking.getUser(), booking);
        }
    }

    /**
     * Validate booking duration based on type
     */
    private void validateBookingDuration(BookingType type, LocalDateTime startTime, LocalDateTime endTime) {
        long durationHours = ChronoUnit.HOURS.between(startTime, endTime);
        
        if (durationHours < type.getMinimumDurationHours()) {
            throw new RuntimeException("Booking duration is less than minimum required for " + type.getDisplayName());
        }
        
        if (durationHours > type.getMaximumDurationHours()) {
            throw new RuntimeException("Booking duration exceeds maximum allowed for " + type.getDisplayName());
        }
    }

    /**
     * Calculate cancellation fee based on timing
     */
    private BigDecimal calculateCancellationFee(Booking booking) {
        LocalDateTime now = LocalDateTime.now();
        long hoursUntilStart = ChronoUnit.HOURS.between(now, booking.getStartTime());

        if (hoursUntilStart >= 24) {
            return BigDecimal.ZERO; // Free cancellation 24+ hours before
        } else if (hoursUntilStart >= 2) {
            return booking.getTotalAmount().multiply(new BigDecimal("0.5")); // 50% fee 2-24 hours before
        } else {
            return booking.getTotalAmount(); // Full charge for last-minute cancellation
        }
    }

    /**
     * Calculate overtime charges
     */
    private BigDecimal calculateOvertimeCharge(Booking booking, LocalDateTime actualEndTime) {
        long overtimeMinutes = ChronoUnit.MINUTES.between(booking.getEndTime(), actualEndTime);
        if (overtimeMinutes <= 0) {
            return BigDecimal.ZERO;
        }

        // Charge 1.5x the hourly rate for overtime
        BigDecimal hourlyRate = booking.getBike().getBasePriceHourly();
        BigDecimal overtimeRate = hourlyRate.multiply(new BigDecimal("1.5"));
        BigDecimal overtimeHours = new BigDecimal(overtimeMinutes).divide(new BigDecimal("60"), 2, java.math.RoundingMode.UP);

        return overtimeRate.multiply(overtimeHours);
    }

    /**
     * Get booking statistics
     */
    @Transactional(readOnly = true)
    public BookingStatistics getBookingStatistics() {
        Object[] stats = bookingRepository.getBookingStatistics(LocalDateTime.now().minusDays(30));
        
        return new BookingStatistics(
            ((Number) stats[0]).longValue(), // totalBookings
            ((Number) stats[1]).longValue(), // completedBookings
            ((Number) stats[2]).longValue(), // activeBookings
            ((Number) stats[3]).longValue(), // cancelledBookings
            ((Number) stats[4]).doubleValue() // avgBookingValue
        );
    }

    /**
     * Booking statistics data class
     */
    public static class BookingStatistics {
        private final long totalBookings;
        private final long completedBookings;
        private final long activeBookings;
        private final long cancelledBookings;
        private final double avgBookingValue;

        public BookingStatistics(long totalBookings, long completedBookings, long activeBookings, 
                               long cancelledBookings, double avgBookingValue) {
            this.totalBookings = totalBookings;
            this.completedBookings = completedBookings;
            this.activeBookings = activeBookings;
            this.cancelledBookings = cancelledBookings;
            this.avgBookingValue = avgBookingValue;
        }

        // Getters
        public long getTotalBookings() { return totalBookings; }
        public long getCompletedBookings() { return completedBookings; }
        public long getActiveBookings() { return activeBookings; }
        public long getCancelledBookings() { return cancelledBookings; }
        public double getAvgBookingValue() { return avgBookingValue; }
        public double getCompletionRate() { 
            return totalBookings > 0 ? (double) completedBookings / totalBookings * 100 : 0;
        }
    }
}
