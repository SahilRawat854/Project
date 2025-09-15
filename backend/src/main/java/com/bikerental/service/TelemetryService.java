package com.bikerental.service;

import com.bikerental.model.Booking;
import com.bikerental.model.TelemetryData;
import com.bikerental.repository.BookingRepository;
import com.bikerental.repository.TelemetryDataRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for handling telemetry data and real-time tracking.
 */
@Service
@Transactional
public class TelemetryService {
    private static final Logger logger = LoggerFactory.getLogger(TelemetryService.class);

    @Autowired
    private TelemetryDataRepository telemetryDataRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Value("${app.booking.speed-limit-kmh:80}")
    private BigDecimal speedLimitKmh;

    /**
     * Process incoming telemetry data
     */
    public void processTelemetryData(Long bookingId, BigDecimal latitude, BigDecimal longitude, 
                                   BigDecimal speed, Integer heading, BigDecimal altitude, 
                                   BigDecimal accuracy, String deviceId) {
        
        // Validate booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        if (!booking.isActive()) {
            logger.warn("Received telemetry for inactive booking: {}", bookingId);
            return;
        }

        // Create telemetry data
        TelemetryData telemetryData = new TelemetryData();
        telemetryData.setBooking(booking);
        telemetryData.setTimestamp(LocalDateTime.now());
        telemetryData.setLatitude(latitude);
        telemetryData.setLongitude(longitude);
        telemetryData.setSpeed(speed);
        telemetryData.setHeading(heading);
        telemetryData.setAltitude(altitude);
        telemetryData.setAccuracy(accuracy);
        telemetryData.setDeviceId(deviceId);
        telemetryData.setSpeedLimit(speedLimitKmh);

        // Check for speed violations
        boolean speedViolation = speed != null && speed.compareTo(speedLimitKmh) > 0;
        telemetryData.setSpeedViolation(speedViolation);

        // Save telemetry data
        TelemetryData savedTelemetry = telemetryDataRepository.save(telemetryData);

        // Handle speed violation
        if (speedViolation) {
            handleSpeedViolation(booking, savedTelemetry);
        }

        // Broadcast real-time location update
        broadcastLocationUpdate(bookingId, savedTelemetry);

        logger.debug("Processed telemetry for booking {}: lat={}, lng={}, speed={}", 
                    bookingId, latitude, longitude, speed);
    }

    /**
     * Broadcast location update via WebSocket
     */
    private void broadcastLocationUpdate(Long bookingId, TelemetryData telemetryData) {
        Map<String, Object> locationUpdate = new HashMap<>();
        locationUpdate.put("bookingId", bookingId);
        locationUpdate.put("latitude", telemetryData.getLatitude());
        locationUpdate.put("longitude", telemetryData.getLongitude());
        locationUpdate.put("speed", telemetryData.getSpeed());
        locationUpdate.put("heading", telemetryData.getHeading());
        locationUpdate.put("timestamp", telemetryData.getTimestamp());
        locationUpdate.put("speedViolation", telemetryData.getSpeedViolation());

        // Broadcast to booking-specific topic
        messagingTemplate.convertAndSend("/topic/booking/" + bookingId + "/location", locationUpdate);

        // Send to user's private queue
        messagingTemplate.convertAndSendToUser(
            telemetryData.getBooking().getUser().getEmail(),
            "/queue/location-updates",
            locationUpdate
        );

        logger.debug("Broadcasted location update for booking {}", bookingId);
    }

    /**
     * Handle speed violation
     */
    private void handleSpeedViolation(Booking booking, TelemetryData telemetryData) {
        // Increment speed violations count
        booking.setSpeedViolations(booking.getSpeedViolations() + 1);
        bookingRepository.save(booking);

        // Create violation alert
        Map<String, Object> violationAlert = new HashMap<>();
        violationAlert.put("bookingId", booking.getId());
        violationAlert.put("userId", booking.getUser().getId());
        violationAlert.put("currentSpeed", telemetryData.getSpeed());
        violationAlert.put("speedLimit", speedLimitKmh);
        violationAlert.put("location", Map.of(
            "latitude", telemetryData.getLatitude(),
            "longitude", telemetryData.getLongitude()
        ));
        violationAlert.put("timestamp", telemetryData.getTimestamp());
        violationAlert.put("violationCount", booking.getSpeedViolations());

        // Send speed violation alert to user
        messagingTemplate.convertAndSendToUser(
            booking.getUser().getEmail(),
            "/queue/speed-alerts",
            violationAlert
        );

        // Send alert to admin/fleet management
        messagingTemplate.convertAndSend("/topic/admin/speed-violations", violationAlert);

        logger.warn("Speed violation detected for booking {}: {} km/h (limit: {} km/h)", 
                   booking.getId(), telemetryData.getSpeed(), speedLimitKmh);
    }

    /**
     * Get telemetry data for booking
     */
    @Transactional(readOnly = true)
    public List<TelemetryData> getBookingTelemetry(Long bookingId) {
        return telemetryDataRepository.findByBookingIdOrderByTimestampDesc(bookingId);
    }

    /**
     * Get latest telemetry for booking
     */
    @Transactional(readOnly = true)
    public TelemetryData getLatestTelemetry(Long bookingId) {
        List<TelemetryData> telemetryList = telemetryDataRepository.findByBookingIdOrderByTimestampDesc(bookingId);
        return telemetryList.isEmpty() ? null : telemetryList.get(0);
    }

    /**
     * Get telemetry data within time range
     */
    @Transactional(readOnly = true)
    public List<TelemetryData> getTelemetryInRange(Long bookingId, LocalDateTime startTime, LocalDateTime endTime) {
        return telemetryDataRepository.findByBookingIdAndTimestampBetween(bookingId, startTime, endTime);
    }

    /**
     * Send emergency alert
     */
    public void sendEmergencyAlert(Long bookingId, String alertType, String message, 
                                 BigDecimal latitude, BigDecimal longitude) {
        
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        Map<String, Object> emergencyAlert = new HashMap<>();
        emergencyAlert.put("bookingId", bookingId);
        emergencyAlert.put("userId", booking.getUser().getId());
        emergencyAlert.put("userName", booking.getUser().getFullName());
        emergencyAlert.put("alertType", alertType);
        emergencyAlert.put("message", message);
        emergencyAlert.put("location", Map.of(
            "latitude", latitude,
            "longitude", longitude
        ));
        emergencyAlert.put("timestamp", LocalDateTime.now());
        emergencyAlert.put("bike", Map.of(
            "id", booking.getBike().getId(),
            "make", booking.getBike().getMake(),
            "model", booking.getBike().getModel(),
            "registrationNo", booking.getBike().getRegistrationNo()
        ));

        // Send to emergency response team
        messagingTemplate.convertAndSend("/topic/admin/emergency-alerts", emergencyAlert);

        // Send to support team
        messagingTemplate.convertAndSend("/topic/support/alerts", emergencyAlert);

        logger.error("Emergency alert for booking {}: {} - {}", bookingId, alertType, message);
    }

    /**
     * Send proximity alert when bike is near pickup/destination
     */
    public void sendProximityAlert(Long bookingId, String alertType, BigDecimal distance) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        Map<String, Object> proximityAlert = new HashMap<>();
        proximityAlert.put("bookingId", bookingId);
        proximityAlert.put("alertType", alertType); // "NEAR_PICKUP" or "NEAR_DESTINATION"
        proximityAlert.put("distance", distance);
        proximityAlert.put("timestamp", LocalDateTime.now());

        // Send to user
        messagingTemplate.convertAndSendToUser(
            booking.getUser().getEmail(),
            "/queue/proximity-alerts",
            proximityAlert
        );

        logger.info("Proximity alert for booking {}: {} (distance: {} km)", 
                   bookingId, alertType, distance);
    }

    /**
     * Start real-time tracking for booking
     */
    public void startTracking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        Map<String, Object> trackingStarted = new HashMap<>();
        trackingStarted.put("bookingId", bookingId);
        trackingStarted.put("message", "Real-time tracking started");
        trackingStarted.put("timestamp", LocalDateTime.now());

        // Notify user that tracking has started
        messagingTemplate.convertAndSendToUser(
            booking.getUser().getEmail(),
            "/queue/tracking-status",
            trackingStarted
        );

        // Notify admin/fleet
        messagingTemplate.convertAndSend("/topic/admin/tracking-started", trackingStarted);

        logger.info("Started real-time tracking for booking {}", bookingId);
    }

    /**
     * Stop real-time tracking for booking
     */
    public void stopTracking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));

        Map<String, Object> trackingStopped = new HashMap<>();
        trackingStopped.put("bookingId", bookingId);
        trackingStopped.put("message", "Real-time tracking stopped");
        trackingStopped.put("timestamp", LocalDateTime.now());

        // Notify user that tracking has stopped
        messagingTemplate.convertAndSendToUser(
            booking.getUser().getEmail(),
            "/queue/tracking-status",
            trackingStopped
        );

        // Notify admin/fleet
        messagingTemplate.convertAndSend("/topic/admin/tracking-stopped", trackingStopped);

        logger.info("Stopped real-time tracking for booking {}", bookingId);
    }

    /**
     * Get speed violations for booking
     */
    @Transactional(readOnly = true)
    public List<TelemetryData> getSpeedViolations(Long bookingId) {
        return telemetryDataRepository.findByBookingIdAndSpeedViolationTrue(bookingId);
    }

    /**
     * Calculate average speed for booking
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateAverageSpeed(Long bookingId) {
        List<TelemetryData> telemetryList = telemetryDataRepository.findByBookingIdOrderByTimestampDesc(bookingId);
        
        if (telemetryList.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalSpeed = telemetryList.stream()
                .filter(t -> t.getSpeed() != null)
                .map(TelemetryData::getSpeed)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long speedReadings = telemetryList.stream()
                .filter(t -> t.getSpeed() != null)
                .count();

        return speedReadings > 0 ? 
               totalSpeed.divide(new BigDecimal(speedReadings), 2, BigDecimal.ROUND_HALF_UP) : 
               BigDecimal.ZERO;
    }

    /**
     * Calculate total distance traveled
     */
    @Transactional(readOnly = true)
    public BigDecimal calculateDistanceTraveled(Long bookingId) {
        List<TelemetryData> telemetryList = telemetryDataRepository.findByBookingIdOrderByTimestampAsc(bookingId);
        
        if (telemetryList.size() < 2) {
            return BigDecimal.ZERO;
        }

        BigDecimal totalDistance = BigDecimal.ZERO;
        
        for (int i = 1; i < telemetryList.size(); i++) {
            TelemetryData prev = telemetryList.get(i - 1);
            TelemetryData curr = telemetryList.get(i);
            
            BigDecimal distance = calculateDistance(
                prev.getLatitude(), prev.getLongitude(),
                curr.getLatitude(), curr.getLongitude()
            );
            
            totalDistance = totalDistance.add(distance);
        }

        return totalDistance;
    }

    /**
     * Calculate distance between two coordinates using Haversine formula
     */
    private BigDecimal calculateDistance(BigDecimal lat1, BigDecimal lon1, BigDecimal lat2, BigDecimal lon2) {
        final int EARTH_RADIUS = 6371; // Earth's radius in kilometers

        double lat1Rad = Math.toRadians(lat1.doubleValue());
        double lon1Rad = Math.toRadians(lon1.doubleValue());
        double lat2Rad = Math.toRadians(lat2.doubleValue());
        double lon2Rad = Math.toRadians(lon2.doubleValue());

        double dLat = lat2Rad - lat1Rad;
        double dLon = lon2Rad - lon1Rad;

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                   Math.cos(lat1Rad) * Math.cos(lat2Rad) *
                   Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        double distance = EARTH_RADIUS * c;

        return new BigDecimal(distance).setScale(3, BigDecimal.ROUND_HALF_UP);
    }
}
