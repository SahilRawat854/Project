package com.bikerental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Telemetry data entity for tracking bike location and speed during rentals.
 * Used for real-time tracking and speed violation detection.
 */
@Entity
@Table(name = "telemetry_data", indexes = {
    @Index(name = "idx_booking_id", columnList = "booking_id"),
    @Index(name = "idx_timestamp", columnList = "timestamp"),
    @Index(name = "idx_speed_violation", columnList = "speed_violation")
})
public class TelemetryData extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    @NotNull(message = "Booking is required")
    private Booking booking;

    @NotNull(message = "Timestamp is required")
    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @Column(name = "latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @Column(name = "longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal longitude;

    @Column(name = "speed", precision = 5, scale = 2)
    private BigDecimal speed; // Speed in km/h

    @Column(name = "heading")
    private Integer heading; // Direction in degrees

    @Column(name = "altitude", precision = 8, scale = 2)
    private BigDecimal altitude; // Altitude in meters

    @Column(name = "accuracy", precision = 5, scale = 2)
    private BigDecimal accuracy; // GPS accuracy in meters

    @Column(name = "battery_level")
    private Integer batteryLevel; // Battery percentage for electric bikes

    @Column(name = "fuel_level")
    private Integer fuelLevel; // Fuel percentage for fuel bikes

    @Column(name = "engine_temperature")
    private Integer engineTemperature; // Engine temperature in Celsius

    @Column(name = "odometer_reading")
    private Integer odometerReading; // Current odometer reading

    @Column(name = "speed_violation")
    private Boolean speedViolation = false; // True if speed limit exceeded

    @Column(name = "speed_limit", precision = 5, scale = 2)
    private BigDecimal speedLimit; // Speed limit at this location

    @Column(name = "location_name")
    private String locationName; // Reverse geocoded location name

    @Column(name = "device_id")
    private String deviceId; // IoT device identifier

    @Column(name = "signal_strength")
    private Integer signalStrength; // Signal strength percentage

    // Constructors
    public TelemetryData() {}

    public TelemetryData(Booking booking, BigDecimal latitude, BigDecimal longitude) {
        this.booking = booking;
        this.latitude = latitude;
        this.longitude = longitude;
        this.timestamp = LocalDateTime.now();
    }

    // Helper methods
    public boolean isSpeedViolation(BigDecimal maxSpeed) {
        return speed != null && maxSpeed != null && speed.compareTo(maxSpeed) > 0;
    }

    public boolean hasAccurateLocation() {
        return accuracy != null && accuracy.compareTo(new BigDecimal("10")) <= 0; // Within 10 meters
    }

    public String getCoordinatesString() {
        return latitude + "," + longitude;
    }

    // Getters and Setters
    public Booking getBooking() {
        return booking;
    }

    public void setBooking(Booking booking) {
        this.booking = booking;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public void setLatitude(BigDecimal latitude) {
        this.latitude = latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public void setLongitude(BigDecimal longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getSpeed() {
        return speed;
    }

    public void setSpeed(BigDecimal speed) {
        this.speed = speed;
    }

    public Integer getHeading() {
        return heading;
    }

    public void setHeading(Integer heading) {
        this.heading = heading;
    }

    public BigDecimal getAltitude() {
        return altitude;
    }

    public void setAltitude(BigDecimal altitude) {
        this.altitude = altitude;
    }

    public BigDecimal getAccuracy() {
        return accuracy;
    }

    public void setAccuracy(BigDecimal accuracy) {
        this.accuracy = accuracy;
    }

    public Integer getBatteryLevel() {
        return batteryLevel;
    }

    public void setBatteryLevel(Integer batteryLevel) {
        this.batteryLevel = batteryLevel;
    }

    public Integer getFuelLevel() {
        return fuelLevel;
    }

    public void setFuelLevel(Integer fuelLevel) {
        this.fuelLevel = fuelLevel;
    }

    public Integer getEngineTemperature() {
        return engineTemperature;
    }

    public void setEngineTemperature(Integer engineTemperature) {
        this.engineTemperature = engineTemperature;
    }

    public Integer getOdometerReading() {
        return odometerReading;
    }

    public void setOdometerReading(Integer odometerReading) {
        this.odometerReading = odometerReading;
    }

    public Boolean getSpeedViolation() {
        return speedViolation;
    }

    public void setSpeedViolation(Boolean speedViolation) {
        this.speedViolation = speedViolation;
    }

    public BigDecimal getSpeedLimit() {
        return speedLimit;
    }

    public void setSpeedLimit(BigDecimal speedLimit) {
        this.speedLimit = speedLimit;
    }

    public String getLocationName() {
        return locationName;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public Integer getSignalStrength() {
        return signalStrength;
    }

    public void setSignalStrength(Integer signalStrength) {
        this.signalStrength = signalStrength;
    }

    @Override
    public String toString() {
        return "TelemetryData{" +
                "id=" + getId() +
                ", booking=" + (booking != null ? booking.getId() : null) +
                ", timestamp=" + timestamp +
                ", latitude=" + latitude +
                ", longitude=" + longitude +
                ", speed=" + speed +
                ", speedViolation=" + speedViolation +
                '}';
    }
}
