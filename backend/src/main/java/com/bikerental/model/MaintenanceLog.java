package com.bikerental.model;

import com.bikerental.model.enums.MaintenanceStatus;
import com.bikerental.model.enums.MaintenanceType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Maintenance log entity for tracking bike service and repairs.
 */
@Entity
@Table(name = "maintenance_logs", indexes = {
    @Index(name = "idx_bike_id", columnList = "bike_id"),
    @Index(name = "idx_status", columnList = "status"),
    @Index(name = "idx_scheduled_date", columnList = "scheduled_date"),
    @Index(name = "idx_maintenance_type", columnList = "maintenance_type")
})
public class MaintenanceLog extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bike_id", nullable = false)
    @NotNull(message = "Bike is required")
    private Bike bike;

    @Enumerated(EnumType.STRING)
    @Column(name = "maintenance_type", nullable = false)
    @NotNull(message = "Maintenance type is required")
    private MaintenanceType maintenanceType;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private MaintenanceStatus status = MaintenanceStatus.SCHEDULED;

    @Column(name = "scheduled_date", nullable = false)
    @NotNull(message = "Scheduled date is required")
    private LocalDateTime scheduledDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;

    @Column(name = "kms_at_service")
    private Integer kmsAtService;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "work_performed", columnDefinition = "TEXT")
    private String workPerformed;

    @Column(name = "parts_replaced", columnDefinition = "TEXT")
    private String partsReplaced;

    @Column(name = "cost", precision = 10, scale = 2)
    private BigDecimal cost = BigDecimal.ZERO;

    @Column(name = "service_provider")
    private String serviceProvider;

    @Column(name = "technician_name")
    private String technicianName;

    @Column(name = "service_center_location")
    private String serviceCenterLocation;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "next_service_due_kms")
    private Integer nextServiceDueKms;

    @Column(name = "next_service_due_date")
    private LocalDateTime nextServiceDueDate;

    @Column(name = "warranty_valid_until")
    private LocalDateTime warrantyValidUntil;

    @Column(name = "invoice_number")
    private String invoiceNumber;

    @Column(name = "invoice_photos")
    private String invoicePhotos; // Comma-separated photo paths

    @Column(name = "before_service_photos")
    private String beforeServicePhotos;

    @Column(name = "after_service_photos")
    private String afterServicePhotos;

    @Column(name = "priority")
    private String priority = "NORMAL"; // LOW, NORMAL, HIGH, URGENT

    @Column(name = "estimated_completion_time")
    private Integer estimatedCompletionTime; // Hours

    @Column(name = "actual_completion_time")
    private Integer actualCompletionTime; // Hours

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by")
    private User completedBy;

    // Constructors
    public MaintenanceLog() {}

    public MaintenanceLog(Bike bike, MaintenanceType maintenanceType, LocalDateTime scheduledDate) {
        this.bike = bike;
        this.maintenanceType = maintenanceType;
        this.scheduledDate = scheduledDate;
    }

    // Helper methods
    public boolean isCompleted() {
        return status == MaintenanceStatus.COMPLETED;
    }

    public boolean isOverdue() {
        return scheduledDate.isBefore(LocalDateTime.now()) && !isCompleted();
    }

    public boolean isInProgress() {
        return status == MaintenanceStatus.IN_PROGRESS;
    }

    public void complete(User completedBy) {
        this.status = MaintenanceStatus.COMPLETED;
        this.completedBy = completedBy;
        this.completedDate = LocalDateTime.now();
    }

    public void cancel(String reason) {
        this.status = MaintenanceStatus.CANCELLED;
        this.notes = (this.notes != null ? this.notes + "\n" : "") + "Cancelled: " + reason;
    }

    // Getters and Setters
    public Bike getBike() {
        return bike;
    }

    public void setBike(Bike bike) {
        this.bike = bike;
    }

    public MaintenanceType getMaintenanceType() {
        return maintenanceType;
    }

    public void setMaintenanceType(MaintenanceType maintenanceType) {
        this.maintenanceType = maintenanceType;
    }

    public MaintenanceStatus getStatus() {
        return status;
    }

    public void setStatus(MaintenanceStatus status) {
        this.status = status;
    }

    public LocalDateTime getScheduledDate() {
        return scheduledDate;
    }

    public void setScheduledDate(LocalDateTime scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
    }

    public Integer getKmsAtService() {
        return kmsAtService;
    }

    public void setKmsAtService(Integer kmsAtService) {
        this.kmsAtService = kmsAtService;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getWorkPerformed() {
        return workPerformed;
    }

    public void setWorkPerformed(String workPerformed) {
        this.workPerformed = workPerformed;
    }

    public String getPartsReplaced() {
        return partsReplaced;
    }

    public void setPartsReplaced(String partsReplaced) {
        this.partsReplaced = partsReplaced;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getServiceProvider() {
        return serviceProvider;
    }

    public void setServiceProvider(String serviceProvider) {
        this.serviceProvider = serviceProvider;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public String getServiceCenterLocation() {
        return serviceCenterLocation;
    }

    public void setServiceCenterLocation(String serviceCenterLocation) {
        this.serviceCenterLocation = serviceCenterLocation;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Integer getNextServiceDueKms() {
        return nextServiceDueKms;
    }

    public void setNextServiceDueKms(Integer nextServiceDueKms) {
        this.nextServiceDueKms = nextServiceDueKms;
    }

    public LocalDateTime getNextServiceDueDate() {
        return nextServiceDueDate;
    }

    public void setNextServiceDueDate(LocalDateTime nextServiceDueDate) {
        this.nextServiceDueDate = nextServiceDueDate;
    }

    public LocalDateTime getWarrantyValidUntil() {
        return warrantyValidUntil;
    }

    public void setWarrantyValidUntil(LocalDateTime warrantyValidUntil) {
        this.warrantyValidUntil = warrantyValidUntil;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public String getInvoicePhotos() {
        return invoicePhotos;
    }

    public void setInvoicePhotos(String invoicePhotos) {
        this.invoicePhotos = invoicePhotos;
    }

    public String getBeforeServicePhotos() {
        return beforeServicePhotos;
    }

    public void setBeforeServicePhotos(String beforeServicePhotos) {
        this.beforeServicePhotos = beforeServicePhotos;
    }

    public String getAfterServicePhotos() {
        return afterServicePhotos;
    }

    public void setAfterServicePhotos(String afterServicePhotos) {
        this.afterServicePhotos = afterServicePhotos;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public Integer getEstimatedCompletionTime() {
        return estimatedCompletionTime;
    }

    public void setEstimatedCompletionTime(Integer estimatedCompletionTime) {
        this.estimatedCompletionTime = estimatedCompletionTime;
    }

    public Integer getActualCompletionTime() {
        return actualCompletionTime;
    }

    public void setActualCompletionTime(Integer actualCompletionTime) {
        this.actualCompletionTime = actualCompletionTime;
    }

    public User getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(User createdBy) {
        this.createdBy = createdBy;
    }

    public User getCompletedBy() {
        return completedBy;
    }

    public void setCompletedBy(User completedBy) {
        this.completedBy = completedBy;
    }

    @Override
    public String toString() {
        return "MaintenanceLog{" +
                "id=" + getId() +
                ", bike=" + (bike != null ? bike.getRegistrationNo() : null) +
                ", maintenanceType=" + maintenanceType +
                ", status=" + status +
                ", scheduledDate=" + scheduledDate +
                '}';
    }
}
