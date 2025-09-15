package com.bikerental.controller;

import com.bikerental.model.Booking;
import com.bikerental.model.enums.BookingType;
import com.bikerental.security.CustomUserDetailsService.UserPrincipal;
import com.bikerental.service.BookingService;
import com.bikerental.service.PricingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST controller for booking operations.
 * Handles booking lifecycle management and pricing.
 */
@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*", maxAge = 3600)
public class BookingController {
    private static final Logger logger = LoggerFactory.getLogger(BookingController.class);

    @Autowired
    private BookingService bookingService;

    @Autowired
    private PricingService pricingService;

    /**
     * Create a new booking
     */
    @PostMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> createBooking(@Valid @RequestBody CreateBookingRequest request,
                                         @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Booking booking = bookingService.createBooking(
                userPrincipal.getId(),
                request.getBikeId(),
                request.getStartTime(),
                request.getEndTime(),
                request.getType(),
                request.isHelmetIncluded(),
                request.isNavigationDeviceIncluded(),
                request.isInsuranceIncluded(),
                request.getPickupLocation()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Booking created successfully");
            response.put("bookingId", booking.getId());
            response.put("totalAmount", booking.getTotalAmount());
            response.put("securityDeposit", booking.getSecurityDeposit());
            response.put("status", booking.getStatus());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            logger.error("Error creating booking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get pricing estimate
     */
    @PostMapping("/estimate")
    public ResponseEntity<?> getPricingEstimate(@Valid @RequestBody PricingEstimateRequest request) {
        try {
            PricingService.PricingEstimate estimate = pricingService.getPricingEstimate(
                request.getBikeId(),
                request.getType(),
                request.getStartTime(),
                request.getEndTime(),
                request.isHelmetIncluded(),
                request.isNavigationDeviceIncluded(),
                request.isInsuranceIncluded()
            );

            return ResponseEntity.ok(estimate);

        } catch (Exception e) {
            logger.error("Error calculating pricing estimate: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", "Failed to calculate pricing estimate"));
        }
    }

    /**
     * Get user's bookings
     */
    @GetMapping
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<Page<Booking>> getUserBookings(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
                   Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Booking> bookings = bookingService.getUserBookings(userPrincipal.getId(), pageable);
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get user's active bookings
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<Booking>> getUserActiveBookings(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<Booking> activeBookings = bookingService.getUserActiveBookings(userPrincipal.getId());
        return ResponseEntity.ok(activeBookings);
    }

    /**
     * Get booking details
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getBooking(@PathVariable Long id,
                                       @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        Optional<Booking> bookingOpt = bookingService.findById(id);
        if (bookingOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Booking booking = bookingOpt.get();
        
        // Check if user owns this booking or is admin
        if (!booking.getUser().getId().equals(userPrincipal.getId()) && 
            !userPrincipal.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"))) {
            return ResponseEntity.status(403)
                .body(Map.of("error", "Access denied to this booking"));
        }

        return ResponseEntity.ok(booking);
    }

    /**
     * Cancel a booking
     */
    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id,
                                         @RequestBody CancelBookingRequest request,
                                         @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Optional<Booking> bookingOpt = bookingService.findById(id);
            if (bookingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Booking booking = bookingOpt.get();
            
            // Check ownership
            if (!booking.getUser().getId().equals(userPrincipal.getId())) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "Access denied to this booking"));
            }

            bookingService.cancelBooking(id, request.getReason(), userPrincipal.getId());

            return ResponseEntity.ok(Map.of("message", "Booking cancelled successfully"));

        } catch (RuntimeException e) {
            logger.error("Error cancelling booking {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Extend a booking
     */
    @PostMapping("/{id}/extend")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> extendBooking(@PathVariable Long id,
                                         @RequestBody ExtendBookingRequest request,
                                         @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            Optional<Booking> bookingOpt = bookingService.findById(id);
            if (bookingOpt.isEmpty()) {
                return ResponseEntity.notFound().build();
            }

            Booking booking = bookingOpt.get();
            
            // Check ownership
            if (!booking.getUser().getId().equals(userPrincipal.getId())) {
                return ResponseEntity.status(403)
                    .body(Map.of("error", "Access denied to this booking"));
            }

            bookingService.extendBooking(id, request.getNewEndTime());

            return ResponseEntity.ok(Map.of("message", "Booking extended successfully"));

        } catch (RuntimeException e) {
            logger.error("Error extending booking {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Start a booking (admin/fleet only)
     */
    @PostMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<?> startBooking(@PathVariable Long id,
                                        @RequestBody StartBookingRequest request,
                                        @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            bookingService.startBooking(
                id,
                userPrincipal.getUsername(),
                request.getHandoffNotes(),
                request.getStartOdometer()
            );

            return ResponseEntity.ok(Map.of("message", "Booking started successfully"));

        } catch (RuntimeException e) {
            logger.error("Error starting booking {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * End a booking (admin/fleet only)
     */
    @PostMapping("/{id}/end")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<?> endBooking(@PathVariable Long id,
                                      @RequestBody EndBookingRequest request,
                                      @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            bookingService.endBooking(
                id,
                userPrincipal.getUsername(),
                request.getReturnNotes(),
                request.getEndOdometer(),
                request.isDamageReported(),
                request.getDamageCost()
            );

            return ResponseEntity.ok(Map.of("message", "Booking completed successfully"));

        } catch (RuntimeException e) {
            logger.error("Error ending booking {}: {}", id, e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get bookings needing handoff (admin/fleet only)
     */
    @GetMapping("/handoff-required")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<List<Booking>> getBookingsNeedingHandoff() {
        List<Booking> bookings = bookingService.getBookingsNeedingHandoff();
        return ResponseEntity.ok(bookings);
    }

    /**
     * Get bookings needing return (admin/fleet only)
     */
    @GetMapping("/return-required")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<List<Booking>> getBookingsNeedingReturn() {
        List<Booking> bookings = bookingService.getBookingsNeedingReturn();
        return ResponseEntity.ok(bookings);
    }

    // Request DTOs
    public static class CreateBookingRequest {
        @NotNull
        private Long bikeId;
        @NotNull
        private LocalDateTime startTime;
        @NotNull
        private LocalDateTime endTime;
        @NotNull
        private BookingType type;
        private boolean helmetIncluded = false;
        private boolean navigationDeviceIncluded = false;
        private boolean insuranceIncluded = false;
        private String pickupLocation;

        // Getters and Setters
        public Long getBikeId() { return bikeId; }
        public void setBikeId(Long bikeId) { this.bikeId = bikeId; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public BookingType getType() { return type; }
        public void setType(BookingType type) { this.type = type; }
        public boolean isHelmetIncluded() { return helmetIncluded; }
        public void setHelmetIncluded(boolean helmetIncluded) { this.helmetIncluded = helmetIncluded; }
        public boolean isNavigationDeviceIncluded() { return navigationDeviceIncluded; }
        public void setNavigationDeviceIncluded(boolean navigationDeviceIncluded) { this.navigationDeviceIncluded = navigationDeviceIncluded; }
        public boolean isInsuranceIncluded() { return insuranceIncluded; }
        public void setInsuranceIncluded(boolean insuranceIncluded) { this.insuranceIncluded = insuranceIncluded; }
        public String getPickupLocation() { return pickupLocation; }
        public void setPickupLocation(String pickupLocation) { this.pickupLocation = pickupLocation; }
    }

    public static class PricingEstimateRequest {
        @NotNull
        private Long bikeId;
        @NotNull
        private BookingType type;
        @NotNull
        private LocalDateTime startTime;
        @NotNull
        private LocalDateTime endTime;
        private boolean helmetIncluded = false;
        private boolean navigationDeviceIncluded = false;
        private boolean insuranceIncluded = false;

        // Getters and Setters
        public Long getBikeId() { return bikeId; }
        public void setBikeId(Long bikeId) { this.bikeId = bikeId; }
        public BookingType getType() { return type; }
        public void setType(BookingType type) { this.type = type; }
        public LocalDateTime getStartTime() { return startTime; }
        public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
        public LocalDateTime getEndTime() { return endTime; }
        public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
        public boolean isHelmetIncluded() { return helmetIncluded; }
        public void setHelmetIncluded(boolean helmetIncluded) { this.helmetIncluded = helmetIncluded; }
        public boolean isNavigationDeviceIncluded() { return navigationDeviceIncluded; }
        public void setNavigationDeviceIncluded(boolean navigationDeviceIncluded) { this.navigationDeviceIncluded = navigationDeviceIncluded; }
        public boolean isInsuranceIncluded() { return insuranceIncluded; }
        public void setInsuranceIncluded(boolean insuranceIncluded) { this.insuranceIncluded = insuranceIncluded; }
    }

    public static class CancelBookingRequest {
        private String reason;

        public String getReason() { return reason; }
        public void setReason(String reason) { this.reason = reason; }
    }

    public static class ExtendBookingRequest {
        @NotNull
        private LocalDateTime newEndTime;

        public LocalDateTime getNewEndTime() { return newEndTime; }
        public void setNewEndTime(LocalDateTime newEndTime) { this.newEndTime = newEndTime; }
    }

    public static class StartBookingRequest {
        private String handoffNotes;
        private Integer startOdometer;

        public String getHandoffNotes() { return handoffNotes; }
        public void setHandoffNotes(String handoffNotes) { this.handoffNotes = handoffNotes; }
        public Integer getStartOdometer() { return startOdometer; }
        public void setStartOdometer(Integer startOdometer) { this.startOdometer = startOdometer; }
    }

    public static class EndBookingRequest {
        private String returnNotes;
        private Integer endOdometer;
        private boolean damageReported = false;
        private BigDecimal damageCost;

        public String getReturnNotes() { return returnNotes; }
        public void setReturnNotes(String returnNotes) { this.returnNotes = returnNotes; }
        public Integer getEndOdometer() { return endOdometer; }
        public void setEndOdometer(Integer endOdometer) { this.endOdometer = endOdometer; }
        public boolean isDamageReported() { return damageReported; }
        public void setDamageReported(boolean damageReported) { this.damageReported = damageReported; }
        public BigDecimal getDamageCost() { return damageCost; }
        public void setDamageCost(BigDecimal damageCost) { this.damageCost = damageCost; }
    }
}
