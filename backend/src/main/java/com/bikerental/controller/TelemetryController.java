package com.bikerental.controller;

import com.bikerental.model.TelemetryData;
import com.bikerental.security.CustomUserDetailsService.UserPrincipal;
import com.bikerental.service.TelemetryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST and WebSocket controller for telemetry operations.
 * Handles real-time bike tracking and telemetry data.
 */
@RestController
@RequestMapping("/api/telemetry")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TelemetryController {
    private static final Logger logger = LoggerFactory.getLogger(TelemetryController.class);

    @Autowired
    private TelemetryService telemetryService;

    /**
     * Submit telemetry data via REST API
     */
    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('USER', 'DEVICE')")
    public ResponseEntity<?> submitTelemetry(@Valid @RequestBody TelemetrySubmissionRequest request,
                                           @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            telemetryService.processTelemetryData(
                request.getBookingId(),
                request.getLatitude(),
                request.getLongitude(),
                request.getSpeed(),
                request.getHeading(),
                request.getAltitude(),
                request.getAccuracy(),
                request.getDeviceId()
            );

            return ResponseEntity.ok(Map.of("message", "Telemetry data processed successfully"));

        } catch (RuntimeException e) {
            logger.error("Error processing telemetry data: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Get telemetry data for booking
     */
    @GetMapping("/booking/{bookingId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TelemetryData>> getBookingTelemetry(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        // TODO: Add authorization check to ensure user owns the booking or is admin
        List<TelemetryData> telemetryData = telemetryService.getBookingTelemetry(bookingId);
        return ResponseEntity.ok(telemetryData);
    }

    /**
     * Get latest telemetry for booking
     */
    @GetMapping("/booking/{bookingId}/latest")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getLatestTelemetry(@PathVariable Long bookingId,
                                              @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        TelemetryData latestTelemetry = telemetryService.getLatestTelemetry(bookingId);
        
        if (latestTelemetry == null) {
            return ResponseEntity.ok(Map.of("message", "No telemetry data available"));
        }

        return ResponseEntity.ok(latestTelemetry);
    }

    /**
     * Get telemetry data within time range
     */
    @GetMapping("/booking/{bookingId}/range")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<List<TelemetryData>> getTelemetryInRange(
            @PathVariable Long bookingId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<TelemetryData> telemetryData = telemetryService.getTelemetryInRange(bookingId, startTime, endTime);
        return ResponseEntity.ok(telemetryData);
    }

    /**
     * Get speed violations for booking
     */
    @GetMapping("/booking/{bookingId}/violations")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<TelemetryData>> getSpeedViolations(
            @PathVariable Long bookingId,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        List<TelemetryData> violations = telemetryService.getSpeedViolations(bookingId);
        return ResponseEntity.ok(violations);
    }

    /**
     * Get booking statistics
     */
    @GetMapping("/booking/{bookingId}/statistics")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> getBookingStatistics(@PathVariable Long bookingId,
                                                 @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        BigDecimal averageSpeed = telemetryService.calculateAverageSpeed(bookingId);
        BigDecimal distanceTraveled = telemetryService.calculateDistanceTraveled(bookingId);
        List<TelemetryData> violations = telemetryService.getSpeedViolations(bookingId);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("averageSpeed", averageSpeed);
        statistics.put("distanceTraveled", distanceTraveled);
        statistics.put("speedViolations", violations.size());
        statistics.put("lastUpdate", telemetryService.getLatestTelemetry(bookingId));

        return ResponseEntity.ok(statistics);
    }

    /**
     * Start tracking for booking
     */
    @PostMapping("/booking/{bookingId}/start-tracking")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<?> startTracking(@PathVariable Long bookingId,
                                         @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            telemetryService.startTracking(bookingId);
            return ResponseEntity.ok(Map.of("message", "Tracking started successfully"));

        } catch (RuntimeException e) {
            logger.error("Error starting tracking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Stop tracking for booking
     */
    @PostMapping("/booking/{bookingId}/stop-tracking")
    @PreAuthorize("hasAnyRole('ADMIN', 'FLEET')")
    public ResponseEntity<?> stopTracking(@PathVariable Long bookingId,
                                        @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            telemetryService.stopTracking(bookingId);
            return ResponseEntity.ok(Map.of("message", "Tracking stopped successfully"));

        } catch (RuntimeException e) {
            logger.error("Error stopping tracking: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Send emergency alert
     */
    @PostMapping("/emergency-alert")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> sendEmergencyAlert(@Valid @RequestBody EmergencyAlertRequest request,
                                              @AuthenticationPrincipal UserPrincipal userPrincipal) {
        try {
            telemetryService.sendEmergencyAlert(
                request.getBookingId(),
                request.getAlertType(),
                request.getMessage(),
                request.getLatitude(),
                request.getLongitude()
            );

            return ResponseEntity.ok(Map.of("message", "Emergency alert sent successfully"));

        } catch (RuntimeException e) {
            logger.error("Error sending emergency alert: {}", e.getMessage());
            return ResponseEntity.badRequest()
                .body(Map.of("error", e.getMessage()));
        }
    }

    // WebSocket message handlers

    /**
     * Handle real-time telemetry data via WebSocket
     */
    @MessageMapping("/telemetry/{bookingId}")
    @SendTo("/topic/booking/{bookingId}/location")
    public Map<String, Object> handleTelemetryUpdate(@DestinationVariable Long bookingId,
                                                    TelemetrySubmissionRequest telemetryData) {
        try {
            telemetryService.processTelemetryData(
                bookingId,
                telemetryData.getLatitude(),
                telemetryData.getLongitude(),
                telemetryData.getSpeed(),
                telemetryData.getHeading(),
                telemetryData.getAltitude(),
                telemetryData.getAccuracy(),
                telemetryData.getDeviceId()
            );

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("timestamp", LocalDateTime.now());
            return response;

        } catch (Exception e) {
            logger.error("Error processing WebSocket telemetry: {}", e.getMessage());
            Map<String, Object> response = new HashMap<>();
            response.put("status", "error");
            response.put("message", e.getMessage());
            return response;
        }
    }

    /**
     * Handle proximity alerts via WebSocket
     */
    @MessageMapping("/proximity-alert/{bookingId}")
    public void handleProximityAlert(@DestinationVariable Long bookingId,
                                   ProximityAlertRequest alertData) {
        try {
            telemetryService.sendProximityAlert(
                bookingId,
                alertData.getAlertType(),
                alertData.getDistance()
            );

        } catch (Exception e) {
            logger.error("Error processing proximity alert: {}", e.getMessage());
        }
    }

    // Request DTOs
    public static class TelemetrySubmissionRequest {
        @NotNull
        private Long bookingId;
        @NotNull
        private BigDecimal latitude;
        @NotNull
        private BigDecimal longitude;
        private BigDecimal speed;
        private Integer heading;
        private BigDecimal altitude;
        private BigDecimal accuracy;
        private String deviceId;

        // Getters and Setters
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public BigDecimal getLatitude() { return latitude; }
        public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
        public BigDecimal getLongitude() { return longitude; }
        public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
        public BigDecimal getSpeed() { return speed; }
        public void setSpeed(BigDecimal speed) { this.speed = speed; }
        public Integer getHeading() { return heading; }
        public void setHeading(Integer heading) { this.heading = heading; }
        public BigDecimal getAltitude() { return altitude; }
        public void setAltitude(BigDecimal altitude) { this.altitude = altitude; }
        public BigDecimal getAccuracy() { return accuracy; }
        public void setAccuracy(BigDecimal accuracy) { this.accuracy = accuracy; }
        public String getDeviceId() { return deviceId; }
        public void setDeviceId(String deviceId) { this.deviceId = deviceId; }
    }

    public static class EmergencyAlertRequest {
        @NotNull
        private Long bookingId;
        @NotNull
        private String alertType;
        private String message;
        @NotNull
        private BigDecimal latitude;
        @NotNull
        private BigDecimal longitude;

        // Getters and Setters
        public Long getBookingId() { return bookingId; }
        public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
        public String getAlertType() { return alertType; }
        public void setAlertType(String alertType) { this.alertType = alertType; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public BigDecimal getLatitude() { return latitude; }
        public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
        public BigDecimal getLongitude() { return longitude; }
        public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    }

    public static class ProximityAlertRequest {
        private String alertType;
        private BigDecimal distance;

        // Getters and Setters
        public String getAlertType() { return alertType; }
        public void setAlertType(String alertType) { this.alertType = alertType; }
        public BigDecimal getDistance() { return distance; }
        public void setDistance(BigDecimal distance) { this.distance = distance; }
    }
}
