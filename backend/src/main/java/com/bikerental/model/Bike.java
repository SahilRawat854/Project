package com.bikerental.model;

import com.bikerental.model.enums.BikeStatus;
import com.bikerental.model.enums.BikeType;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Bike entity representing rental bikes in the system.
 * Supports both company-owned and peer-to-peer bikes.
 */
@Entity
@Table(name = "bikes", indexes = {
    @Index(name = "idx_owner_id", columnList = "owner_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_location", columnList = "location_lat, location_lng"),
    @Index(name = "idx_registration_no", columnList = "registration_no", unique = true)
})
public class Bike extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private User owner; // null for company-owned bikes

    @NotBlank(message = "Model is required")
    @Column(name = "model", nullable = false)
    private String model;

    @NotBlank(message = "Make is required")
    @Column(name = "make", nullable = false)
    private String make;

    @NotNull(message = "Year is required")
    @Min(value = 1900, message = "Year must be valid")
    @Max(value = 2030, message = "Year must be valid")
    @Column(name = "year", nullable = false)
    private Integer year;

    @NotBlank(message = "Registration number is required")
    @Column(name = "registration_no", unique = true, nullable = false)
    private String registrationNo;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private BikeType type = BikeType.STANDARD;

    @NotNull(message = "Location latitude is required")
    @DecimalMin(value = "-90.0", message = "Latitude must be between -90 and 90")
    @DecimalMax(value = "90.0", message = "Latitude must be between -90 and 90")
    @Column(name = "location_lat", nullable = false, precision = 10, scale = 8)
    private BigDecimal locationLat;

    @NotNull(message = "Location longitude is required")
    @DecimalMin(value = "-180.0", message = "Longitude must be between -180 and 180")
    @DecimalMax(value = "180.0", message = "Longitude must be between -180 and 180")
    @Column(name = "location_lng", nullable = false, precision = 11, scale = 8)
    private BigDecimal locationLng;

    @Column(name = "location_address")
    private String locationAddress;

    @NotNull(message = "Odometer reading is required")
    @Min(value = 0, message = "Odometer reading must be non-negative")
    @Column(name = "odometer", nullable = false)
    private Integer odometer = 0;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BikeStatus status = BikeStatus.AVAILABLE;

    @NotNull(message = "Base hourly price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Column(name = "base_price_hourly", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePriceHourly;

    @NotNull(message = "Base daily price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Column(name = "base_price_daily", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePriceDaily;

    @NotNull(message = "Base monthly price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Column(name = "base_price_monthly", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePriceMonthly;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "features", columnDefinition = "TEXT")
    private String features; // JSON string of bike features

    @Column(name = "helmet_available")
    private Boolean helmetAvailable = false;

    @Column(name = "helmet_price", precision = 10, scale = 2)
    private BigDecimal helmetPrice = BigDecimal.ZERO;

    @Column(name = "navigation_device_available")
    private Boolean navigationDeviceAvailable = false;

    @Column(name = "navigation_device_price", precision = 10, scale = 2)
    private BigDecimal navigationDevicePrice = BigDecimal.ZERO;

    @Column(name = "insurance_available")
    private Boolean insuranceAvailable = false;

    @Column(name = "insurance_price", precision = 10, scale = 2)
    private BigDecimal insurancePrice = BigDecimal.ZERO;

    @Column(name = "fuel_type")
    private String fuelType;

    @Column(name = "engine_capacity")
    private Integer engineCapacity;

    @Column(name = "color")
    private String color;

    @Column(name = "is_peer_to_peer")
    private Boolean isPeerToPeer = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_service_odometer")
    private Integer lastServiceOdometer = 0;

    @Column(name = "next_service_due")
    private Integer nextServiceDue;

    // Image paths stored as comma-separated string
    @Column(name = "image_paths", columnDefinition = "TEXT")
    private String imagePaths;

    // One-to-many relationships
    @OneToMany(mappedBy = "bike", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "bike", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<MaintenanceLog> maintenanceLogs = new ArrayList<>();

    // Constructors
    public Bike() {}

    public Bike(String model, String make, Integer year, String registrationNo) {
        this.model = model;
        this.make = make;
        this.year = year;
        this.registrationNo = registrationNo;
    }

    // Helper methods
    public boolean isAvailable() {
        return status == BikeStatus.AVAILABLE && isActive;
    }

    public boolean isRented() {
        return status == BikeStatus.RENTED;
    }

    public boolean needsService() {
        return nextServiceDue != null && odometer >= nextServiceDue;
    }

    public String getDisplayName() {
        return year + " " + make + " " + model;
    }

    public boolean isCompanyOwned() {
        return owner == null;
    }

    public List<String> getImagePathsList() {
        if (imagePaths == null || imagePaths.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return List.of(imagePaths.split(","));
    }

    public void setImagePathsList(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            this.imagePaths = null;
        } else {
            this.imagePaths = String.join(",", paths);
        }
    }

    // Getters and Setters
    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getMake() {
        return make;
    }

    public void setMake(String make) {
        this.make = make;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public String getRegistrationNo() {
        return registrationNo;
    }

    public void setRegistrationNo(String registrationNo) {
        this.registrationNo = registrationNo;
    }

    public BikeType getType() {
        return type;
    }

    public void setType(BikeType type) {
        this.type = type;
    }

    public BigDecimal getLocationLat() {
        return locationLat;
    }

    public void setLocationLat(BigDecimal locationLat) {
        this.locationLat = locationLat;
    }

    public BigDecimal getLocationLng() {
        return locationLng;
    }

    public void setLocationLng(BigDecimal locationLng) {
        this.locationLng = locationLng;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        this.locationAddress = locationAddress;
    }

    public Integer getOdometer() {
        return odometer;
    }

    public void setOdometer(Integer odometer) {
        this.odometer = odometer;
    }

    public BikeStatus getStatus() {
        return status;
    }

    public void setStatus(BikeStatus status) {
        this.status = status;
    }

    public BigDecimal getBasePriceHourly() {
        return basePriceHourly;
    }

    public void setBasePriceHourly(BigDecimal basePriceHourly) {
        this.basePriceHourly = basePriceHourly;
    }

    public BigDecimal getBasePriceDaily() {
        return basePriceDaily;
    }

    public void setBasePriceDaily(BigDecimal basePriceDaily) {
        this.basePriceDaily = basePriceDaily;
    }

    public BigDecimal getBasePriceMonthly() {
        return basePriceMonthly;
    }

    public void setBasePriceMonthly(BigDecimal basePriceMonthly) {
        this.basePriceMonthly = basePriceMonthly;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFeatures() {
        return features;
    }

    public void setFeatures(String features) {
        this.features = features;
    }

    public Boolean getHelmetAvailable() {
        return helmetAvailable;
    }

    public void setHelmetAvailable(Boolean helmetAvailable) {
        this.helmetAvailable = helmetAvailable;
    }

    public BigDecimal getHelmetPrice() {
        return helmetPrice;
    }

    public void setHelmetPrice(BigDecimal helmetPrice) {
        this.helmetPrice = helmetPrice;
    }

    public Boolean getNavigationDeviceAvailable() {
        return navigationDeviceAvailable;
    }

    public void setNavigationDeviceAvailable(Boolean navigationDeviceAvailable) {
        this.navigationDeviceAvailable = navigationDeviceAvailable;
    }

    public BigDecimal getNavigationDevicePrice() {
        return navigationDevicePrice;
    }

    public void setNavigationDevicePrice(BigDecimal navigationDevicePrice) {
        this.navigationDevicePrice = navigationDevicePrice;
    }

    public Boolean getInsuranceAvailable() {
        return insuranceAvailable;
    }

    public void setInsuranceAvailable(Boolean insuranceAvailable) {
        this.insuranceAvailable = insuranceAvailable;
    }

    public BigDecimal getInsurancePrice() {
        return insurancePrice;
    }

    public void setInsurancePrice(BigDecimal insurancePrice) {
        this.insurancePrice = insurancePrice;
    }

    public String getFuelType() {
        return fuelType;
    }

    public void setFuelType(String fuelType) {
        this.fuelType = fuelType;
    }

    public Integer getEngineCapacity() {
        return engineCapacity;
    }

    public void setEngineCapacity(Integer engineCapacity) {
        this.engineCapacity = engineCapacity;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public Boolean getIsPeerToPeer() {
        return isPeerToPeer;
    }

    public void setIsPeerToPeer(Boolean isPeerToPeer) {
        this.isPeerToPeer = isPeerToPeer;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getLastServiceOdometer() {
        return lastServiceOdometer;
    }

    public void setLastServiceOdometer(Integer lastServiceOdometer) {
        this.lastServiceOdometer = lastServiceOdometer;
    }

    public Integer getNextServiceDue() {
        return nextServiceDue;
    }

    public void setNextServiceDue(Integer nextServiceDue) {
        this.nextServiceDue = nextServiceDue;
    }

    public String getImagePaths() {
        return imagePaths;
    }

    public void setImagePaths(String imagePaths) {
        this.imagePaths = imagePaths;
    }

    public List<Booking> getBookings() {
        return bookings;
    }

    public void setBookings(List<Booking> bookings) {
        this.bookings = bookings;
    }

    public List<MaintenanceLog> getMaintenanceLogs() {
        return maintenanceLogs;
    }

    public void setMaintenanceLogs(List<MaintenanceLog> maintenanceLogs) {
        this.maintenanceLogs = maintenanceLogs;
    }

    @Override
    public String toString() {
        return "Bike{" +
                "id=" + getId() +
                ", make='" + make + '\'' +
                ", model='" + model + '\'' +
                ", year=" + year +
                ", registrationNo='" + registrationNo + '\'' +
                ", status=" + status +
                '}';
    }
}
